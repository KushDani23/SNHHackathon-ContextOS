package com.contextos.app

import com.contextos.app.context.TemporalPredictor
import com.contextos.app.model.ContextFeatures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemporalPredictorTest {

    @Test
    fun emptySamplesReturnsSafeDefaults() {
        val predictor = TemporalPredictor(alpha = 0.5f)
        val forecast = predictor.predict(emptyList())
        assertEquals(0, forecast.sampleCount)
        assertEquals(100f, forecast.predictedBatteryPct, 0.01f)
    }

    @Test
    fun emaTracksTrendAcrossSamples() {
        val predictor = TemporalPredictor(alpha = 0.5f)
        val samples = listOf(
            ContextFeatures(accelStdDev = 0.2f, micRms = 0.02f, batteryPct = 50, isNetworkGood = true),
            ContextFeatures(accelStdDev = 1.4f, micRms = 0.12f, batteryPct = 30, isNetworkGood = false),
            ContextFeatures(accelStdDev = 1.8f, micRms = 0.16f, batteryPct = 10, isNetworkGood = false)
        )

        val forecast = predictor.predict(samples)

        assertEquals(3, forecast.sampleCount)
        // EMA battery: 50 -> 0.5*30 + 0.5*50 = 40 -> 0.5*10 + 0.5*40 = 25
        assertEquals(25f, forecast.predictedBatteryPct, 0.01f)
        assertTrue(forecast.predictedAccelStdDev > 1.0f)
        assertTrue(forecast.predictedMicRms > 0.08f)
        assertTrue(forecast.predictedNetworkScore < 0.5f)
    }
}
