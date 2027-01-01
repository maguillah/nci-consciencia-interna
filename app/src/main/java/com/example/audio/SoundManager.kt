package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Motor de som suave offline via síntese senoidal (zero arquivos externos e zero rede).
 * Produz tons discretos para respiração, acerto, alerta de impulso e conclusão.
 */
class SoundManager(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Default)
    @Volatile var enabled: Boolean = true

    private fun playSine(freqHz: Double, durationMs: Int, volume: Double = 0.16, fadeOut: Boolean = true) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val attack = if (i < sampleRate / 100) i.toDouble() / (sampleRate / 100) else 1.0
                    val decay = if (fadeOut) exp(-3.5 * i.toDouble() / numSamples) else 1.0
                    val wave = sin(2.0 * PI * freqHz * t) * attack * decay * volume
                    samples[i] = (wave * Short.MAX_VALUE).toInt().toShort()
                }
                val bufferSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            }
        }
    }

    fun playTick() {
        playSine(freqHz = 528.0, durationMs = 70, volume = 0.10)
    }

    fun playBreathCue() {
        playSine(freqHz = 396.0, durationMs = 240, volume = 0.11)
    }

    fun playSuccess() {
        playSine(freqHz = 523.25, durationMs = 150, volume = 0.14)
        scope.launch {
            Thread.sleep(105L)
            playSine(freqHz = 659.25, durationMs = 180, volume = 0.15)
            Thread.sleep(115L)
            playSine(freqHz = 783.99, durationMs = 280, volume = 0.13)
        }
    }

    fun playWarning() {
        playSine(freqHz = 220.0, durationMs = 220, volume = 0.14)
    }

    fun playTap() {
        playSine(freqHz = 440.0, durationMs = 55, volume = 0.08)
    }

    fun vibrateLight() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(25L)
            }
        }
    }
}
