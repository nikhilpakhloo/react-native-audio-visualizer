package com.margelo.nitro.audio

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import java.util.*

class NativeAudioVisualizerView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        strokeCap = Paint.Cap.ROUND
    }

    private var type: String = "wave"
    private var color: Int = Color.parseColor("#075e54")
    private val waveHistory = LinkedList<Double>()
    private val maxWavePoints = 50
    
    // For Bars peak effect
    private val barPulls = FloatArray(32) { 0f }
    private val barPeaks = FloatArray(32) { 0f }

    init {
        for (i in 0 until maxWavePoints) {
            waveHistory.add(0.0)
        }
    }

    fun setType(type: String) {
        this.type = type
        if (type == "bars") {
            // Reset peaks when switching to bars
            barPulls.fill(0f)
            barPeaks.fill(0f)
        }
        invalidate()
    }

    fun setColor(color: String) {
        try {
            this.color = Color.parseColor(color)
        } catch (e: Exception) {
            this.color = Color.DKGRAY
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        paint.color = this.color
        val loudness = AudioVisualizer.sharedLoudness
        val frequencies = AudioVisualizer.sharedFrequencies
        val isRecording = AudioVisualizer.isRecording

        if (!isRecording) return

        when (type) {
            "wave" -> drawWave(canvas, loudness)
            "strings" -> drawStrings(canvas, loudness)
            "bars" -> drawBars(canvas, frequencies)
        }

        if (isRecording) {
            postInvalidateDelayed(16) // Smoother 60FPS
        }
    }

    private var phase = 0f

    private fun drawWave(canvas: Canvas, loudness: Double) {
        val w = width.toFloat()
        val h = height.toFloat()
        val centerY = h / 2
        
        paint.style = Paint.Style.STROKE
        val path = Path()
        val amplitude = (loudness.toFloat() * h * 0.45f).coerceAtLeast(10f)
        
        for (layer in 0 until 3) {
            paint.alpha = if (layer == 0) 255 else if (layer == 1) 140 else 70
            paint.strokeWidth = if (layer == 0) 7f else 4f
            
            path.reset()
            path.moveTo(0f, centerY)
            
            val layerPhase = phase + (layer * 1.2f)
            val frequency = 0.015f + (layer * 0.01f)
            
            for (x in 0 until w.toInt() step 4) {
                val xf = x.toFloat()
                val scaling = Math.sin(Math.PI * xf / w).toFloat()
                val y = centerY + (amplitude * Math.sin((xf * frequency + layerPhase).toDouble()).toFloat() * scaling)
                path.lineTo(xf, y)
            }
            canvas.drawPath(path, paint)
        }
        
        phase += 0.12f
        paint.style = Paint.Style.FILL
        paint.alpha = 255
    }

    private fun drawStrings(canvas: Canvas, loudness: Double) {
        waveHistory.removeFirst()
        waveHistory.add(loudness)

        val w = width.toFloat()
        val h = height.toFloat()
        val centerY = h / 2
        val step = w / (maxWavePoints - 1)

        for (i in 0 until maxWavePoints) {
            val val0 = waveHistory[i].toFloat()
            val x = i * step
            val barHeight = Math.max(4f, val0 * h * 0.9f)
            
            // Draw a main neon line
            paint.alpha = 255
            paint.strokeWidth = 4f
            canvas.drawLine(x, centerY - barHeight / 2, x, centerY + barHeight / 2, paint)
            
            // Draw a glowing aura around it
            paint.alpha = 60
            paint.strokeWidth = 12f
            canvas.drawLine(x, centerY - barHeight / 2 - 5, x, centerY + barHeight / 2 + 5, paint)
        }
        paint.alpha = 255
    }

    private fun drawBars(canvas: Canvas, frequencies: DoubleArray) {
        val w = width.toFloat()
        val h = height.toFloat()
        val numBars = 32
        val barWidth = (w / numBars) * 0.7f
        val gap = (w / numBars) * 0.3f

        for (i in 0 until numBars) {
            // Interpolate from the 8 frequency bins we get from native
            val freqIdx = (i.toFloat() / numBars * 7).toInt()
            val targetVal = frequencies[freqIdx].toFloat()
            
            // Smooth the bar movement (Lerp)
            barPulls[i] = barPulls[i] * 0.7f + targetVal * 0.3f
            
            val val0 = barPulls[i]
            val x = i * (barWidth + gap) + gap / 2
            val barHeight = Math.max(12f, val0 * h * 0.8f)
            
            // Draw the main bar with a gradient look (alpha based on height)
            paint.alpha = (150 + val0 * 105).toInt().coerceIn(0, 255)
            val rect = RectF(x, h - barHeight, x + barWidth, h - 2f)
            canvas.drawRoundRect(rect, 8f, 8f, paint)
            
            // Draw the Peak marker
            if (barHeight > barPeaks[i]) {
                barPeaks[i] = barHeight
            } else {
                barPeaks[i] = Math.max(0f, barPeaks[i] - 4f) // Gravity effect
            }
            
            paint.alpha = 255
            canvas.drawRect(x, h - barPeaks[i] - 10f, x + barWidth, h - barPeaks[i] - 6f, paint)
        }
        paint.alpha = 255
    }
}
