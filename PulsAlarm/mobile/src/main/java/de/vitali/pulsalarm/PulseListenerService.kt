package de.vitali.pulsalarm

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

/** Wird automatisch geweckt, sobald die Uhr etwas schickt – die Handy-App muss nicht offen sein. */
class PulseListenerService : WearableListenerService() {

    override fun onMessageReceived(event: MessageEvent) {
        PulseLogic.lastNode = event.sourceNodeId
        when (event.path) {
            "/hr" -> String(event.data).toIntOrNull()?.let { PulseLogic.onBpm(this, it) }
            "/start" -> {
                PulseLogic.reset()
                Speaker.say(this, "Puls-Alarm gestartet")
            }
            "/stop" -> {
                PulseLogic.reset()
                Speaker.say(this, "Puls-Alarm beendet")
            }
        }
    }
}
