package com.contextos.app.context

import com.contextos.app.model.ContextFeatures
import com.contextos.app.model.ForecastedContext

/**
 * Computes an Exponential Moving Average (EMA) forecast over the last N context samples.
 * NOTE: Unit-tested, but NOT wired into PolicyEngine yet.
 */
class TemporalPredictor(private val alpha: Float = 0.4f) {

    init {
        require(alpha in 0.01f..1.0f) { "alpha must be in (0, 1]" }
    }

    fun predict(samples: List<ContextFeatures>): ForecastedContext {
        if (samples.isEmpty()) {
            return ForecastedContext(
                predictedAccelStdDev = 0f,
                predictedMicRms = 0f,
                predictedBatteryPct = 100f,
                predictedNetworkScore = 1f,
                sampleCount = 0
            )
        }

        var emaAccel = samples.first().accelStdDev
        var emaMic = samples.first().micRms
        var emaBatt = samples.first().batteryPct.toFloat()
        var emaNet = if (samples.first().isNetworkGood) 1f else 0f

        for (i in 1 until samples.size) {
            val s = samples[i]
            emaAccel = alpha * s.accelStdDev + (1f - alpha) * emaAccel
            emaMic = alpha * s.micRms + (1f - alpha) * emaMic
            emaBatt = alpha * s.batteryPct.toFloat() + (1f - alpha) * emaBatt
            val netVal = if (s.isNetworkGood) 1f else 0f
            emaNet = alpha * netVal + (1f - alpha) * emaNet
        }

        return ForecastedContext(
            predictedAccelStdDev = emaAccel,
            predictedMicRms = emaMic,
            predictedBatteryPct = emaBatt,
            predictedNetworkScore = emaNet,
            sampleCount = samples.size
        )
    }
}
