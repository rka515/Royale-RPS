package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticStyle {
    LIGHT_TAP,
    COUNTDOWN_PULSE,
    WIN_BURST,
    LOSS_THUD,
    CELEBRATION_FANFARE
}

class HapticManager(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    @Volatile
    var hapticsEnabled: Boolean = true

    fun trigger(style: HapticStyle) {
        if (!hapticsEnabled) return
        val vib = vibrator ?: return
        try {
            if (!vib.hasVibrator()) return
            val ringer = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
            if (ringer == AudioManager.RINGER_MODE_SILENT) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (style) {
                    HapticStyle.LIGHT_TAP -> VibrationEffect.createOneShot(18L, 110)
                    HapticStyle.COUNTDOWN_PULSE -> VibrationEffect.createOneShot(28L, 150)
                    HapticStyle.WIN_BURST -> VibrationEffect.createWaveform(
                        longArrayOf(0, 35, 45, 55),
                        intArrayOf(0, 180, 0, 240),
                        -1
                    )
                    HapticStyle.LOSS_THUD -> VibrationEffect.createOneShot(65L, 160)
                    HapticStyle.CELEBRATION_FANFARE -> VibrationEffect.createWaveform(
                        longArrayOf(0, 40, 50, 40, 50, 80),
                        intArrayOf(0, 180, 0, 210, 0, 255),
                        -1
                    )
                }
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(
                    when (style) {
                        HapticStyle.LIGHT_TAP -> 18L
                        HapticStyle.COUNTDOWN_PULSE -> 28L
                        HapticStyle.WIN_BURST -> 75L
                        HapticStyle.LOSS_THUD -> 65L
                        HapticStyle.CELEBRATION_FANFARE -> 120L
                    }
                )
            }
        } catch (_: Throwable) {
            // Safe fallback if vibration service unavailable
        }
    }
}
