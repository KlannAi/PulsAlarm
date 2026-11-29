package de.vitali.pulsalarm

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

/** Einstellungen + Test-Ansage. Muss beim Joggen NICHT offen sein. */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val age = SystemClock.elapsedRealtime() - PulseLogic.lastAt
            status.text = if (PulseLogic.lastAt > 0 && age < 10_000) {
                "Uhr verbunden – Puls: ${PulseLogic.lastBpm}"
            } else {
                "Keine Daten von der Uhr (auf der Uhr Start drücken)"
            }
            status.setTextColor(
                when {
                    PulseLogic.alarmActive && age < 10_000 -> Color.parseColor("#D32F2F")
                    age < 10_000 -> Color.parseColor("#2E7D32")
                    else -> Color.parseColor("#555555")
                }
            )
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        val high = findViewById<EditText>(R.id.high)
        val low = findViewById<EditText>(R.id.low)
        val repeat = findViewById<EditText>(R.id.repeat)

        high.setText(Prefs.high(this).toString())
        low.setText(Prefs.low(this).toString())
        repeat.setText(Prefs.repeatSec(this).toString())

        findViewById<Button>(R.id.save).setOnClickListener {
            val h = high.text.toString().toIntOrNull()
            val l = low.text.toString().toIntOrNull()
            val r = repeat.text.toString().toIntOrNull()
            if (h == null || l == null || r == null || l >= h) {
                Toast.makeText(this, "Bitte Zahlen prüfen (Entwarnung muss kleiner als Grenzwert sein)", Toast.LENGTH_LONG).show()
            } else {
                Prefs.save(this, h, l, r)
                PulseLogic.reset()
                Toast.makeText(this, "Gespeichert", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.test).setOnClickListener {
            Speaker.say(this, "Puls ${Prefs.high(this)}, langsamer")
            PulseLogic.vibrate(this)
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
