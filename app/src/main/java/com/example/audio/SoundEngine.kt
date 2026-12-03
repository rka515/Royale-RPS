package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    BUTTON_TAP,
    COUNTDOWN_TICK,
    COUNTDOWN_SHOOT,
    HAND_REVEAL,
    ROUND_WIN,
    ROUND_LOSS,
    ROUND_DRAW,
    CONFETTI_POP,
    MATCH_FANFARE
}

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val sampleRate = 22050
    private val sfxBuffers: Map<SoundEffect, ShortArray> by lazy { buildAllEffects() }

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            updateMusicPlayback()
        }

    @Volatile
    var sfxVolume: Float = 0.85f

    @Volatile
    var musicVolume: Float = 0.45f

    @Volatile
    private var isForeground: Boolean = false

    private var musicJob: Job? = null
    @Volatile
    private var musicTrack: AudioTrack? = null

    fun onForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        updateMusicPlayback()
    }

    fun applySettings(
        soundEnabled: Boolean,
        musicEnabled: Boolean,
        sfxVolume: Float,
        musicVolume: Float
    ) {
        this.soundEnabled = soundEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        if (this.musicEnabled != musicEnabled) {
            this.musicEnabled = musicEnabled
        } else {
            updateMusicPlayback()
        }
    }

    private fun isDeviceSilent(): Boolean {
        return try {
            val mode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
            mode != AudioManager.RINGER_MODE_NORMAL
        } catch (_: Throwable) {
            false
        }
    }

    fun play(effect: SoundEffect) {
        if (!soundEnabled || sfxVolume <= 0.01f || isDeviceSilent()) return
        val samples = sfxBuffers[effect] ?: return
        val vol = sfxVolume

        scope.launch {
            playStaticSamples(samples, vol)
        }
    }

    private suspend fun playStaticSamples(samples: ShortArray, volume: Float) {
        var track: AudioTrack? = null
        try {
            val byteSize = samples.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.setVolume(volume)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 60L
            delay(durationMs)
        } catch (_: Throwable) {
            // Safe fallback on headless/test environments without audio hardware
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun updateMusicPlayback() {
        if (musicEnabled && isForeground && !isDeviceSilent() && musicVolume > 0.01f) {
            if (musicJob?.isActive == true) return
            startMusicLoop()
        } else {
            stopMusicLoop()
        }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            try {
                val loopSamples = buildAmbientMusicLoop()
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                musicTrack = track
                track.play()

                val chunkSize = 2048
                var idx = 0
                while (isActive && musicEnabled && isForeground) {
                    if (isDeviceSilent() || musicVolume <= 0.01f) {
                        delay(250)
                        continue
                    }
                    track.setVolume(musicVolume * 0.55f)
                    val end = (idx + chunkSize).coerceAtMost(loopSamples.size)
                    track.write(loopSamples, idx, end - idx)
                    idx = if (end >= loopSamples.size) 0 else end
                }
            } catch (_: Throwable) {
                // Safe no-op in Robolectric/emulator without audio sink
            } finally {
                releaseMusicTrack()
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
        releaseMusicTrack()
    }

    private fun releaseMusicTrack() {
        try {
            musicTrack?.stop()
        } catch (_: Throwable) {
        }
        try {
            musicTrack?.release()
        } catch (_: Throwable) {
        }
        musicTrack = null
    }

    fun release() {
        stopMusicLoop()
        scope.cancel()
    }

    private fun buildAllEffects(): Map<SoundEffect, ShortArray> = mapOf(
        SoundEffect.BUTTON_TAP to synthSweep(680.0, 420.0, 55, 0.45),
        SoundEffect.COUNTDOWN_TICK to synthSweep(520.0, 640.0, 90, 0.55),
        SoundEffect.COUNTDOWN_SHOOT to synthChord(listOf(523.25, 659.25, 783.99), 180, 0.65),
        SoundEffect.HAND_REVEAL to synthReveal(),
        SoundEffect.ROUND_WIN to synthSequence(
            listOf(523.25 to 85, 659.25 to 85, 783.99 to 95, 1046.50 to 160),
            0.65
        ),
        SoundEffect.ROUND_LOSS to synthLossWah(),
        SoundEffect.ROUND_DRAW to synthSequence(
            listOf(587.33 to 90, 587.33 to 130),
            0.5
        ),
        SoundEffect.CONFETTI_POP to synthConfettiPop(),
        SoundEffect.MATCH_FANFARE to synthSequence(
            listOf(
                523.25 to 110,
                659.25 to 110,
                783.99 to 110,
                783.99 to 130,
                1046.50 to 320
            ),
            0.72
        )
    )

    private fun synthSweep(startHz: Double, endHz: Double, durationMs: Int, amp: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - t) * exp(-t * 3.0)
            val sample = (sin(phase) * 0.8 + sin(phase * 2.0) * 0.2) * env * amp
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthChord(freqs: List<Double>, durationMs: Int, amp: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val attack = (t / 0.08).coerceAtMost(1.0)
            val env = attack * exp(-t * 4.2)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * i / sampleRate)
            }
            val sample = (sum / freqs.size) * env * amp
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthSequence(notes: List<Pair<Double, Int>>, amp: Double): ShortArray {
        val chunks = notes.map { (freq, ms) ->
            val count = (sampleRate * ms) / 1000
            ShortArray(count) { i ->
                val t = i.toDouble() / count
                val attack = (t / 0.06).coerceAtMost(1.0)
                val env = attack * exp(-t * 3.2)
                val val1 = sin(2.0 * PI * freq * i / sampleRate)
                val val2 = 0.25 * sin(2.0 * PI * freq * 2.0 * i / sampleRate)
                ((val1 + val2) * 0.8 * env * amp * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
        val total = chunks.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(result, offset)
            offset += chunk.size
        }
        return result
    }

    private fun synthLossWah(): ShortArray {
        val count = (sampleRate * 380) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 390.0 - 155.0 * t + 12.0 * sin(2.0 * PI * 6.0 * t)
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - t * 0.35) * exp(-t * 1.8)
            val sample = (sin(phase) * 0.75 + sin(phase * 1.5) * 0.25) * env * 0.55
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthReveal(): ShortArray {
        val count = (sampleRate * 130) / 1000
        val out = ShortArray(count)
        val rng = Random(42)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = 210.0 - 90.0 * t
            phase += 2.0 * PI * freq / sampleRate
            val thump = sin(phase) * exp(-t * 6.0) * 0.65
            val whoosh = (rng.nextDouble() * 2.0 - 1.0) * (1.0 - t) * 0.18
            out[i] = ((thump + whoosh) * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthConfettiPop(): ShortArray {
        val count = (sampleRate * 380) / 1000
        val out = ShortArray(count)
        val rng = Random(7)
        val sparkles = listOf(1174.66, 1396.91, 1567.98, 2093.0)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val popNoise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.6
            var shimmer = 0.0
            for ((idx, f) in sparkles.withIndex()) {
                val delayStart = idx * 0.12
                if (t >= delayStart) {
                    val localT = t - delayStart
                    shimmer += sin(2.0 * PI * f * i / sampleRate) * exp(-localT * 8.0)
                }
            }
            val sample = (popNoise + shimmer * 0.22) * 0.75
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun buildAmbientMusicLoop(): ShortArray {
        // 8-beat gentle emerald lounge progression (~5.0 seconds seamless loop)
        val notes = listOf(
            261.63, 329.63, 392.00, 523.25,
            293.66, 349.23, 440.00, 523.25,
            246.94, 329.63, 392.00, 493.88,
            220.00, 261.63, 329.63, 392.00
        )
        val stepSamples = (sampleRate * 310) / 1000
        val out = ShortArray(stepSamples * notes.size)
        for ((step, freq) in notes.withIndex()) {
            val bassFreq = freq / 2.0
            for (i in 0 until stepSamples) {
                val t = i.toDouble() / stepSamples
                val env = (t / 0.08).coerceAtMost(1.0) * exp(-t * 2.8)
                val pad = sin(2.0 * PI * freq * i / sampleRate) * 0.55 +
                    sin(2.0 * PI * bassFreq * i / sampleRate) * 0.35
                val sample = pad * env * 0.32
                out[step * stepSamples + i] = (sample * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
        return out
    }
}
