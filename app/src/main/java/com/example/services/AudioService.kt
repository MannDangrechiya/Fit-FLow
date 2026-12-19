package com.example.services

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class AudioService(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var toneGenerator: ToneGenerator? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    var soundEnabled: Boolean = true
    var voiceEnabled: Boolean = true

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
        runCatching {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = runCatching {
                val res = tts?.setLanguage(Locale.US)
                res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }.getOrDefault(false)
            tts?.setSpeechRate(0.96f)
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

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
        }
    }

    fun playCoach(script: String) {
        if (!voiceEnabled || !ttsReady) return
        runCatching {
            if (_isSpeaking.value) {
                stopCoach()
                return
            }
            val id = UUID.randomUUID().toString()
            _isSpeaking.value = true
            tts?.speak(script, TextToSpeech.QUEUE_FLUSH, null, id)
        }.onFailure {
            _isSpeaking.value = false
        }
    }

    fun stopCoach() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun playBeep() {
        if (!soundEnabled) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 160)
        }
    }

    fun playTick() {
        if (!soundEnabled) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 85)
        }
    }

    fun playSetComplete() {
        if (!soundEnabled) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 220)
        }
    }

    fun playWorkoutComplete() {
        if (!soundEnabled) return
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 350)
        }
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        runCatching {
            toneGenerator?.release()
        }
        tts = null
        toneGenerator = null
        _isSpeaking.value = false
    }
}
