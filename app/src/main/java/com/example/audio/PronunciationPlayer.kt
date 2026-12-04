package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URLEncoder
import java.util.Locale

class PronunciationPlayer(context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var mediaPlayer: MediaPlayer? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.95f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
                ttsReady = true
            }
        }
    }

    /**
     * Plays crisp Youdao native pronunciation audio (type=2 US, type=1 UK) for words/short phrases,
     * falling back seamlessly to Android TextToSpeech if streaming fails.
     */
    fun speakWordYoudao(word: String, ukAccent: Boolean = false) {
        val clean = word.trim().take(120)
        if (clean.isBlank()) return
        stop()

        val encoded = URLEncoder.encode(clean, "UTF-8")
        val type = if (ukAccent) 1 else 2
        val audioUrl = "https://dict.youdao.com/dictvoice?audio=$encoded&type=$type"

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener {
                    _isSpeaking.value = true
                    start()
                }
                setOnCompletionListener {
                    _isSpeaking.value = false
                    releaseSafely()
                }
                setOnErrorListener { _, _, _ ->
                    _isSpeaking.value = false
                    releaseSafely()
                    speakTts(clean, ukAccent)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            speakTts(clean, ukAccent)
        }
    }

    fun speakTts(text: String, ukAccent: Boolean = false) {
        val clean = text.trim()
        if (clean.isBlank()) return
        stop()
        if (!ttsReady) return

        tts?.language = if (ukAccent) Locale.UK else Locale.US
        // Chunk long articles so Android TTS queue reads smoothly without hitting max utterance length
        val chunks = clean.chunked(1800)
        chunks.forEachIndexed { index, chunk ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(chunk, mode, null, "lexi_utt_$index")
        }
        _isSpeaking.value = true
    }

    fun stop() {
        releaseSafely()
        tts?.stop()
        _isSpeaking.value = false
    }

    private fun releaseSafely() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
