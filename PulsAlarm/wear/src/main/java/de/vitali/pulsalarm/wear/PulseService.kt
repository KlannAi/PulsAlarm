package de.vitali.pulsalarm.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable

/**
 * Läuft im Hintergrund (auch bei dunklem Display), liest den Pulssensor
 * und schickt den Wert alle 2 Sekunden ans Handy.
 * Stört Samsung Health nicht – der Sensor wird nur mitgelesen.
 */
class PulseService : Service(), SensorEventListener, MessageClient.OnMessageReceivedListener {

    companion object {
        @Volatile var running = false
        @Volatile var lastBpm = 0
        @Volatile var alarm = false // vom Handy gesetzt: Grenze überschritten -> Zahl rot
        private const val CHANNEL = "puls"
        private const val SEND_INTERVAL_MS = 2_000L
        private const val NODE_REFRESH_MS = 30_000L
    }

    private lateinit var sensorManager: SensorManager
    private var wakeLock: PowerManager.WakeLock? = null
    private var nodeIds: List<String> = emptyList()
    private var lastSent = 0L
    private var lastNodeRefresh = 0L

    override fun onCreate() {
        super.onCreate()
        startAsForeground()

        sensorManager = getSystemService(SensorManager::class.java)
        val hr = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
        if (hr == null) {
            stopSelf()
            return
        }

        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PulsAlarm::hr")
            .apply { acquire(4 * 60 * 60 * 1000L) } // max. 4 Stunden

        sensorManager.registerListener(this, hr, SensorManager.SENSOR_DELAY_NORMAL)
        running = true
        lastBpm = 0
        alarm = false
        Wearable.getMessageClient(this).addListener(this)
        refreshNodes { send("/start", "") }
    }

    /** Rückmeldung vom Handy: Alarm an (vibrieren + rot) oder Entwarnung. */
    override fun onMessageReceived(event: MessageEvent) {
        when (event.path) {
            "/alarm" -> {
                alarm = true
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1)
                )
            }
            "/ok" -> alarm = false
        }
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Puls-Alarm", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val n: Notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_heart)
            .setContentTitle("Puls-Alarm aktiv")
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else {
            startForeground(1, n)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.accuracy == SensorManager.SENSOR_STATUS_NO_CONTACT) return
        val bpm = event.values.firstOrNull()?.toInt() ?: return
        if (bpm <= 0) return
        lastBpm = bpm

        val now = SystemClock.elapsedRealtime()
        if (now - lastSent >= SEND_INTERVAL_MS) {
            lastSent = now
            if (nodeIds.isEmpty() || now - lastNodeRefresh > NODE_REFRESH_MS) {
                refreshNodes { send("/hr", bpm.toString()) }
            } else {
                send("/hr", bpm.toString())
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    /** Holt die verbundenen Geräte (= das Handy). */
    private fun refreshNodes(then: () -> Unit) {
        lastNodeRefresh = SystemClock.elapsedRealtime()
        Wearable.getNodeClient(this).connectedNodes
            .addOnSuccessListener { nodes ->
                nodeIds = nodes.map { it.id }
                then()
            }
    }

    private fun send(path: String, payload: String) {
        val client = Wearable.getMessageClient(this)
        for (id in nodeIds) client.sendMessage(id, path, payload.toByteArray())
    }

    override fun onDestroy() {
        if (running) {
            sensorManager.unregisterListener(this)
            Wearable.getMessageClient(this).removeListener(this)
            send("/stop", "")
        }
        running = false
        lastBpm = 0
        alarm = false
        wakeLock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
