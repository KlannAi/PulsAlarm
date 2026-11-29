package de.vitali.pulsalarm

import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import com.google.android.gms.wearable.Wearable

/**
 * Regeln:
 *  - Puls >= Grenzwert (139)  -> Ansage "Puls 141, langsamer" + Vibration (Handy + Uhr), Zahlen rot
 *  - bleibt sie drüber        -> Wiederholung alle X Sekunden (60)
 *  - fällt unter Entwarnung (135) -> "Puls okay", Zahlen wieder normal, Alarm wieder scharf
 */
object PulseLogic {

    @Volatile var lastBpm = 0
    @Volatile var lastAt = 0L
    @Volatile var alarmActive = false
    @Volatile var lastNode: String? = null

    private var lastAnnounce = 0L

    @Synchronized
    fun reset() {
        alarmActive = false
        lastAnnounce = 0L
    }

    @Synchronized
    fun onBpm(ctx: Context, bpm: Int) {
        val now = SystemClock.elapsedRealtime()
        // Länger als 2 Minuten nichts gehört -> neuer Lauf, Zustand zurücksetzen
        if (now - lastAt > 120_000) alarmActive = false
        lastBpm = bpm
        lastAt = now

        val high = Prefs.high(ctx)
        val low = Prefs.low(ctx)
        val repeatMs = Prefs.repeatSec(ctx) * 1000L

        when {
            !alarmActive && bpm >= high -> {
                alarmActive = true
                lastAnnounce = now
                alarm(ctx, bpm)
            }
            alarmActive && bpm < low -> {
                alarmActive = false
                Speaker.say(ctx, "Puls okay")
                toWatch(ctx, "/ok")
            }
            alarmActive && repeatMs > 0 && now - lastAnnounce >= repeatMs -> {
                lastAnnounce = now
                alarm(ctx, bpm)
            }
        }
    }

    private fun alarm(ctx: Context, bpm: Int) {
        Speaker.say(ctx, "Puls $bpm, langsamer")
        vibrate(ctx)
        toWatch(ctx, "/alarm")
    }

    fun vibrate(ctx: Context) {
        @Suppress("DEPRECATION")
        val v = ctx.applicationContext.getSystemService(Vibrator::class.java) ?: return
        v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1))
    }

    private fun toWatch(ctx: Context, path: String) {
        val node = lastNode ?: return
        Wearable.getMessageClient(ctx.applicationContext).sendMessage(node, path, ByteArray(0))
    }
}
