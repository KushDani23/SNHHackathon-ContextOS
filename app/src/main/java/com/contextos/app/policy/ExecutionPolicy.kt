package com.contextos.app.policy

enum class NotificationMode {
    NORMAL,
    IMPORTANT_ONLY,
    SILENT
}

data class ExecutionPolicy(
    val sensorSamplingHz: Int = 5,
    val syncIntervalSec: Int = 60,
    val notificationMode: NotificationMode = NotificationMode.NORMAL,
    val screenTimeoutMs: Long = 30_000L,
    val audioTtsEnabled: Boolean = false,
    val reason: String = "Default balanced policy"
)
