package de.vitali.pulsalarm.wear

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView

/** Einfacher Bildschirm auf der Uhr: Puls-Anzeige + Start/Stopp. */
class MainActivity : Activity() {

    private lateinit var bpmText: TextView
    private lateinit var toggle: Button
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bpmText = findViewById(R.id.bpm)
        toggle = findViewById(R.id.toggle)

        toggle.setOnClickListener {
            if (PulseService.running) {
                stopService(Intent(this, PulseService::class.java))
            } else {
                startIfPermitted()
            }
            handler.postDelayed({ refresh() }, 300)
        }
    }

    private fun startIfPermitted() {
        val needed = mutableListOf(Manifest.permission.BODY_SENSORS)
        if (Build.VERSION.SDK_INT >= 33) needed += Manifest.permission.POST_NOTIFICATIONS
        val missing = needed.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty()) {
            startForegroundService(Intent(this, PulseService::class.java))
        } else {
            requestPermissions(missing.toTypedArray(), 1)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (checkSelfPermission(Manifest.permission.BODY_SENSORS) == PackageManager.PERMISSION_GRANTED) {
            startForegroundService(Intent(this, PulseService::class.java))
        } else {
            bpmText.text = "Keine Berechtigung"
        }
    }

    private fun refresh() {
        if (PulseService.running) {
            bpmText.text = if (PulseService.lastBpm > 0) PulseService.lastBpm.toString() else "--"
            bpmText.setTextColor(if (PulseService.alarm) Color.parseColor("#FF3B30") else Color.WHITE)
            toggle.text = "Stopp"
        } else {
            bpmText.text = "Aus"
            bpmText.setTextColor(Color.WHITE)
            toggle.text = "Start"
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }
}
