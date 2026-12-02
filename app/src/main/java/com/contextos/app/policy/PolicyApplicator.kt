package com.contextos.app.policy

import com.contextos.app.sensors.SensorCollector

/**
 * Applies ExecutionPolicy at runtime.
 * Currently applies sensorSamplingHz and notificationMode only.
 */
class PolicyApplicator(private val sensorCollector: SensorCollector) {

    var activeNotificationMode: NotificationMode = NotificationMode.NORMAL
        private set

    var activeAudioTtsEnabled: Boolean = false
        private set

    fun apply(policy: ExecutionPolicy) {
        sensorCollector.updateSamplingRate(policy.sensorSamplingHz)
        activeNotificationMode = policy.notificationMode
        activeAudioTtsEnabled = policy.audioTtsEnabled

        // TODO: apply policy.syncIntervalSec via WorkManager PeriodicWorkRequest
        // TODO: apply policy.screenTimeoutMs via Settings.System.SCREEN_OFF_TIMEOUT (requires WRITE_SETTINGS)
    }
}
