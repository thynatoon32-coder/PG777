package com.example.pg77slot.utils

import android.media.ToneGenerator
import android.media.AudioManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SoundEngine {
    private val _sfxEnabled = MutableStateFlow(true)
    val sfxEnabled: StateFlow<Boolean> = _sfxEnabled.asStateFlow()

    private val _bgmEnabled = MutableStateFlow(true)
    val bgmEnabled: StateFlow<Boolean> = _bgmEnabled.asStateFlow()

    private var toneGen: ToneGenerator? = null

    init {
        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (_: Exception) {}
    }

    fun toggleSfx(enabled: Boolean) {
        _sfxEnabled.value = enabled
    }

    fun toggleBgm(enabled: Boolean) {
        _bgmEnabled.value = enabled
    }

    fun playClick() {
        if (!_sfxEnabled.value) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
        } catch (_: Exception) {}
    }

    fun playSpin() {
        if (!_sfxEnabled.value) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_DTMF_1, 120)
        } catch (_: Exception) {}
    }

    fun playWin() {
        if (!_sfxEnabled.value) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_DTMF_S, 250)
        } catch (_: Exception) {}
    }

    fun playScatter() {
        if (!_sfxEnabled.value) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_DTMF_D, 300)
        } catch (_: Exception) {}
    }
}
