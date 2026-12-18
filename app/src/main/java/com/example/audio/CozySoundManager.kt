package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle cozy kawaii music-box background music and cute sound effects
 * procedurally with AudioTrack so it works offline without external media assets.
 */
class CozySoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var isEnabled: Boolean = true
    private var isForeground: Boolean = true

    private val sampleRate = 22050

    // Cozy pastel pentatonic melody in C major (frequencies in Hz)
    private val melodyNotes = listOf(
        523.25, 659.25, 783.99, 1046.50,
        880.00, 783.99, 659.25, 587.33,
        523.25, 587.33, 659.25, 783.99,
        659.25, 587.33, 523.25, 0.0
    )

    fun setMusicEnabled(enabled: Boolean) {
        isEnabled = enabled
        updatePlayback()
    }

    fun onForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        updatePlayback()
    }

    private fun updatePlayback() {
        if (isEnabled && isForeground) {
            if (musicJob == null || musicJob?.isActive != true) {
                startLoop()
            }
        } else {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun startLoop() {
        musicJob = scope.launch {
            val noteDurationMs = 420
            val samplesPerNote = (sampleRate * noteDurationMs) / 1000
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samplesPerNote * 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                var idx = 0
                val buffer = ShortArray(samplesPerNote)
                while (isActive && isEnabled && isForeground) {
                    val freq = melodyNotes[idx % melodyNotes.size]
                    idx++
                    for (i in 0 until samplesPerNote) {
                        if (freq <= 0.0) {
                            buffer[i] = 0
                        } else {
                            val t = i.toDouble() / sampleRate
                            val env = exp(-5.2 * t) * (1.0 - exp(-90.0 * t))
                            val tone = sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)
                            buffer[i] = (tone * env * 1800.0).toInt().coerceIn(-32767, 32767).toShort()
                        }
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // Ignore audio errors on headless/test environments
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun playSparkleChime() {
        if (!isEnabled || !isForeground) return
        playToneSequence(listOf(880.0, 1174.66, 1567.98), 75)
    }

    fun playPurchaseCoin() {
        if (!isEnabled || !isForeground) return
        playToneSequence(listOf(987.77, 1318.51), 90)
    }

    fun playTapPop() {
        if (!isEnabled || !isForeground) return
        playToneSequence(listOf(659.25), 55)
    }

    fun playCameraShutter() {
        if (!isEnabled || !isForeground) return
        playToneSequence(listOf(1200.0, 800.0), 45)
    }

    private fun playToneSequence(freqs: List<Double>, noteMs: Int) {
        scope.launch {
            val samplesPerNote = (sampleRate * noteMs) / 1000
            val totalSamples = samplesPerNote * freqs.size
            val buffer = ShortArray(totalSamples)
            freqs.forEachIndexed { fIdx, freq ->
                for (i in 0 until samplesPerNote) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-14.0 * t) * (1.0 - exp(-120.0 * t))
                    val sample = sin(2.0 * PI * freq * t) * env * 3200.0
                    buffer[fIdx * samplesPerNote + i] = sample.toInt().coerceIn(-32767, 32767).toShort()
                }
            }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes((totalSamples * 2).coerceAtLeast(1024))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.write(buffer, 0, buffer.size)
                track.play()
                delay((noteMs * freqs.size + 40).toLong())
            } catch (_: Throwable) {
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        musicJob?.cancel()
        musicJob = null
    }
}
