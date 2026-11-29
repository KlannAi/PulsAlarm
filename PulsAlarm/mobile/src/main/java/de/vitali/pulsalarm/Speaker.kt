package de.vitali.pulsalarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Sprachansage über die Kopfhörer.
 * Die Musik (Spotify etc.) wird währenddessen leiser gedreht und läuft danach normal weiter.
 */
object Speaker {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null
    private var audioManager: AudioManager? = null
    private var focus: AudioFocusRequest? = null

    private val attrs: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    @Synchronized
    fun say(ctx: Context, text: String) {
        val app = ctx.applicationContext
        if (tts == null) {
            audioManager = app.getSystemService(AudioManager::class.java)
            pending = text
            tts = TextToSpeech(app) { status -> onInit(status) }
            return
        }
        if (!ready) {
            pending = text
            return
        }
        speakNow(text)
    }

    @Synchronized
    private fun onInit(status: Int) {
        val t = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            tts = null
            return
        }
        t.language = Locale.GERMAN
        t.setAudioAttributes(attrs)
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = releaseFocus()
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = releaseFocus()
        })
        ready = true
        pending?.let { speakNow(it) }
        pending = null
    }

    private fun speakNow(text: String) {
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .build()
        focus = req
        audioManager?.requestAudioFocus(req)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "puls")
    }

    private fun releaseFocus() {
        focus?.let { audioManager?.abandonAudioFocusRequest(it) }
        focus = null
    }
}
