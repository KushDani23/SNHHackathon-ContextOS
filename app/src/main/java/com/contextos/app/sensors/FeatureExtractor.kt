package com.contextos.app.sensors

import com.contextos.app.model.ContextFeatures
import com.contextos.app.model.RawSensorSnapshot
import kotlin.math.sqrt

class FeatureExtractor {

    fun extract(snapshot: RawSensorSnapshot): ContextFeatures {
        val accelStd = computeStdDev(snapshot.accelMagnitudes)
        return ContextFeatures(
            accelStdDev = accelStd,
            micRms = snapshot.micRms,
            batteryPct = snapshot.batteryPct,
            isCharging = snapshot.isCharging,
            isNetworkGood = snapshot.isNetworkGood,
            timestampMs = snapshot.timestampMs
        )
    }

    private fun computeStdDev(values: List<Float>): Float {
        if (values.size < 2) return 0f
        val mean = values.average().toFloat()
        var variance = 0f
        for (v in values) {
            val diff = v - mean
            variance += diff * diff
        }
        return sqrt(variance / values.size)
    }
}
