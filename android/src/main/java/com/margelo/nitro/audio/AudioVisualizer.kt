package com.margelo.nitro.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.Keep
import com.facebook.proguard.annotations.DoNotStrip
import com.margelo.nitro.NitroModules
import kotlin.math.*

@DoNotStrip
@Keep
class AudioVisualizer : HybridAudioVisualizerSpec() {
    companion object {
        var sharedLoudness: Double = 0.0
        var sharedFrequencies: DoubleArray = DoubleArray(8)
        var isRecording: Boolean = false
    }

    private var audioRecord: AudioRecord? = null
    private var bufferSize = 0
    private var isCapturing = false
    private val sampleRate = 44100
    private var audioBuffer: ShortArray? = null
    private var captureThread: Thread? = null
    
    private var currentLoudness: Double = 0.0
    private val fftSize = 1024
    private val latestSamples = DoubleArray(fftSize)
    private var currentFrequencies = DoubleArray(8)

    @SuppressLint("MissingPermission")
    override fun start() {
        if (isCapturing) return

        bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (bufferSize < fftSize) bufferSize = fftSize

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
            audioRecord?.release()
            audioRecord = null
            throw Exception("Failed to initialize AudioRecord")
        }

        audioBuffer = ShortArray(bufferSize)
        audioRecord?.startRecording()
        isCapturing = true

        captureThread = Thread {
            val fftReal = DoubleArray(fftSize)
            val fftImag = DoubleArray(fftSize)
            
            while (isCapturing) {
                val record = audioRecord
                val buffer = audioBuffer
                if (record != null && buffer != null) {
                    val read = record.read(buffer, 0, bufferSize)
                    if (read > 0) {
                        // 1. Calculate Loudness (RMS)
                        var sum = 0.0
                        for (i in 0 until read) {
                            val sample = buffer[i].toDouble()
                            sum += sample * sample
                            
                            // 2. Fill latest samples for FFT (sliding window)
                            if (i < fftSize) {
                                latestSamples[i] = sample / 32768.0
                            }
                        }
                        val rms = sqrt(sum / read)
                        currentLoudness = (rms / 8192.0).coerceIn(0.0, 1.0)
                        sharedLoudness = currentLoudness

                        // 3. Compute FFT for real frequencies
                        for (i in 0 until fftSize) {
                            fftReal[i] = latestSamples[i] * (0.54 - 0.46 * cos(2.0 * PI * i / (fftSize - 1))) // Hamming window
                            fftImag[i] = 0.0
                        }
                        
                        applyFFT(fftReal, fftImag)

                        // 4. Group into 8 bins
                        val newFreqs = DoubleArray(8)
                        val binSize = (fftSize / 2) / 8
                        for (i in 0 until 8) {
                            var binMag = 0.0
                            for (j in 0 until binSize) {
                                val idx = i * binSize + j
                                binMag += sqrt(fftReal[idx] * fftReal[idx] + fftImag[idx] * fftImag[idx])
                            }
                            newFreqs[i] = (binMag / binSize * 10.0).coerceIn(0.0, 1.0)
                        }
                        currentFrequencies = newFreqs
                        sharedFrequencies = currentFrequencies
                    }
                }
                Thread.sleep(16)
            }
        }.apply { start() }
        isRecording = true
    }

    override fun stop() {
        isCapturing = false
        isRecording = false
        captureThread?.join(500)
        captureThread = null
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        currentLoudness = 0.0
        sharedLoudness = 0.0
        currentFrequencies = DoubleArray(8)
        sharedFrequencies = DoubleArray(8)
    }

    override fun getLoudness(): Double = currentLoudness

    override fun getFrequencies(): DoubleArray = currentFrequencies

    // Basic Iterative Cooley-Tukey FFT
    private fun applyFFT(real: DoubleArray, imag: DoubleArray) {
        val n = real.size
        var j = 0
        for (i in 0 until n - 1) {
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
            var k = n / 2
            while (k <= j) {
                j -= k
                k /= 2
            }
            j += k
        }

        var length = 2
        while (length <= n) {
            val ang = 2.0 * PI / length
            val wkr = cos(ang)
            val wki = -sin(ang)
            var i = 0
            while (i < n) {
                var wr = 1.0
                var wi = 0.0
                for (m in 0 until length / 2) {
                    val uIdx = i + m
                    val vIdx = i + m + length / 2
                    val tr = wr * real[vIdx] - wi * imag[vIdx]
                    val ti = wr * imag[vIdx] + wi * real[vIdx]
                    real[vIdx] = real[uIdx] - tr
                    imag[vIdx] = imag[uIdx] - ti
                    real[uIdx] += tr
                    imag[uIdx] += ti
                    val nextWr = wr * wkr - wi * wki
                    wi = wr * wki + wi * wkr
                    wr = nextWr
                }
                i += length
            }
            length *= 2
        }
    }
}
