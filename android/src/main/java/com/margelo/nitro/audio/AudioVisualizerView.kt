package com.margelo.nitro.audio

import com.margelo.nitro.audio.NativeAudioVisualizerView
import android.content.Context

class AudioVisualizerView(context: Context) : HybridAudioVisualizerViewSpec() {
    override val view = NativeAudioVisualizerView(context)

    override var type: VisType = VisType.WAVE
        set(value) {
            field = value
            view.setType(value.name.lowercase())
        }

    override var color: String = "#075e54"
        set(value) {
            field = value
            view.setColor(value)
        }

    override var isRecording: Boolean = false
        set(value) {
            field = value
            // view handles animation via postInvalidateDelayed if Recording is true
            view.invalidate()
        }
}
