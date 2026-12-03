package com.contextos.app.context

import com.contextos.app.model.ActivityState
import com.contextos.app.model.BatteryState
import com.contextos.app.model.ContextFeatures
import com.contextos.app.model.ContextState
import com.contextos.app.model.NetworkState
import com.contextos.app.model.NoiseState

class ContextClassifier {

    fun classify(features: ContextFeatures): ContextState {
        // TODO: DRIVING state stub (requires speed/activity recognition)
        val activity = if (features.accelStdDev >= WALKING_ACCEL_STD_THRESHOLD) {
            ActivityState.WALKING
        } else {
            ActivityState.STATIONARY
        }

        val noise = if (features.micRms >= NOISY_MIC_RMS_THRESHOLD) {
            NoiseState.NOISY
        } else {
            NoiseState.QUIET
        }

        val battery = when {
            features.isCharging -> BatteryState.CHARGING
            features.batteryPct <= LOW_BATTERY_PCT_THRESHOLD -> BatteryState.LOW
            else -> BatteryState.NORMAL
        }

        val network = if (features.isNetworkGood) {
            NetworkState.GOOD
        } else {
            NetworkState.POOR
        }

        return ContextState(
            activity = activity,
            noise = noise,
            battery = battery,
            network = network,
            timestampMs = features.timestampMs
        )
    }

    companion object {
        const val WALKING_ACCEL_STD_THRESHOLD = 1.2f
        const val NOISY_MIC_RMS_THRESHOLD = 0.08f
        const val LOW_BATTERY_PCT_THRESHOLD = 20
    }
}
