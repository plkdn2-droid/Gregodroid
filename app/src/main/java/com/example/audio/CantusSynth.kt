package com.example.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

class CantusSynth {
    private var audioTrack: AudioTrack? = null
    private val sampleRate = 22050 // Optimized sample rate for CPU efficiency

    @Synchronized
    fun start() {
        if (audioTrack != null) return
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBufferSize.coerceAtLeast(8192),
                AudioTrack.MODE_STREAM
            )
            audioTrack?.play()
        } catch (e: Exception) {
            Log.e("CantusSynth", "Failed to start AudioTrack", e)
        }
    }

    @Synchronized
    fun stop() {
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            Log.e("CantusSynth", "Error releasing AudioTrack", e)
        }
        audioTrack = null
    }

    /**
     * Synthesizes and plays a pitch.
     * @param frequency frequency in Hz
     * @param durationMs duration in milliseconds
     * @param hasVibrato if true, applies a delicate 6.5Hz modulation (Quilisma effect)
     */
    suspend fun playPitch(frequency: Double, durationMs: Long, hasVibrato: Boolean = false) {
        if (frequency <= 0.0) {
            playRest(durationMs)
            return
        }

        if (audioTrack == null) {
            start()
        }

        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val tailSamples = (sampleRate * 0.45).toInt() // Cathedral reverberation tails (450ms)
        val totalSamples = numSamples + tailSamples
        
        val attackSamples = (sampleRate * 0.06).toInt().coerceAtMost(numSamples / 4) // 60ms attack
        val decaySamples = (sampleRate * 0.08).toInt().coerceAtMost(numSamples / 4)  // 80ms play decay

        withContext(Dispatchers.Default) {
            // 1. Synthesize core dry vocal/organ signals (including harmonics)
            val drySignal = DoubleArray(totalSamples)
            for (i in 0 until numSamples) {
                val currentFreq = if (hasVibrato) {
                    val modalMod = 1.0 + 0.012 * sin(2.0 * Math.PI * 6.5 * i / sampleRate)
                    frequency * modalMod
                } else {
                    frequency
                }

                val t = i.toDouble() / sampleRate
                val angle = 2.0 * Math.PI * currentFreq * t
                
                // Composite voice waveform: fundamental + warm odd overtones simulating human choir "Ooo"
                var sampleVal = sin(angle) * 1.0 +
                                 sin(2.0 * angle) * 0.22 +
                                 sin(3.0 * angle) * 0.12 +
                                 sin(4.0 * angle) * 0.04

                // Normalize composite signal
                sampleVal /= 1.38

                // Apply soft linear envelope to block speaker pop
                val envelope = when {
                    i < attackSamples -> i.toDouble() / attackSamples
                    i > numSamples - decaySamples -> (numSamples - i).toDouble() / decaySamples
                    else -> 1.0
                }
                
                drySignal[i] = sampleVal * envelope
            }

            // 2. Synthesize Cathedral Echo chamber (DSP feedback delay lines)
            val delay1 = (sampleRate * 0.15).toInt() // 150ms primary echo
            val feedback1 = 0.32
            
            val delay2 = (sampleRate * 0.25).toInt() // 250ms secondary reflection
            val feedback2 = 0.22

            val outputShorTs = ShortArray(totalSamples)
            
            for (i in 0 until totalSamples) {
                var mixed = drySignal[i]
                
                // Primary reflection
                if (i >= delay1) {
                    mixed += feedback1 * drySignal[i - delay1]
                }
                // Secondary reflection
                if (i >= delay2) {
                    mixed += feedback2 * drySignal[i - delay2]
                }

                // Compress signal slightly to keep it safe from clipping
                val cappedVal = mixed.coerceIn(-1.0, 1.0)
                outputShorTs[i] = (cappedVal * 32767.0 * 0.65).toInt().toShort()
            }

            // Write the reverbed signal to the AudioTrack for streaming
            audioTrack?.write(outputShorTs, 0, totalSamples)
        }
    }

    suspend fun playRest(durationMs: Long) {
        withContext(Dispatchers.Default) {
            // Add a clean silence delay
            val delayFrame = durationMs.coerceAtLeast(50)
            kotlinx.coroutines.delay(delayFrame)
        }
    }
}
