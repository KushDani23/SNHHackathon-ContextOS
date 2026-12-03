package com.contextos.app.model

enum class ActivityState {
    WALKING,
    STATIONARY,
    // TODO: DRIVING state stub - not yet classified
    DRIVING
}

enum class NoiseState {
    NOISY,
    QUIET
}

enum class BatteryState {
    LOW,
    NORMAL,
    CHARGING
}

enum class NetworkState {
    GOOD,
    POOR
}

data class RawSensorSnapshot(
    val accelMagnitudes: List<Float> = emptyList(),
    val micRms: Float = 0f,
    val batteryPct: Int = 100,
    val isCharging: Boolean = false,
    val isNetworkGood: Boolean = true,
    val measuredAccelHz: Float = 0f,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ContextFeatures(
    val accelStdDev: Float = 0f,
    val micRms: Float = 0f,
    val batteryPct: Int = 100,
    val isCharging: Boolean = false,
    val isNetworkGood: Boolean = true,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ContextState(
    val activity: ActivityState = ActivityState.STATIONARY,
    val noise: NoiseState = NoiseState.QUIET,
    val battery: BatteryState = BatteryState.NORMAL,
    val network: NetworkState = NetworkState.GOOD,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ForecastedContext(
    val predictedAccelStdDev: Float,
    val predictedMicRms: Float,
    val predictedBatteryPct: Float,
    val predictedNetworkScore: Float,
    val sampleCount: Int
)
