package com.contextos.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.contextos.app.policy.ExecutionPolicy

@Composable
fun MetricsScreen(
    activePolicy: ExecutionPolicy,
    policyEvaluations: Int,
    sensorSamplesSaved: Int
) {
    val baselineHz = 5
    val baselineSyncSec = 60
    val hzDeltaPct = ((baselineHz - activePolicy.sensorSamplingHz) * 100) / baselineHz
    val syncMultiplier = activePolicy.syncIntervalSec.toFloat() / baselineSyncSec

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Performance Metrics (Before vs After)", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Static Baseline (Default Settings)", style = MaterialTheme.typography.titleMedium)
                Text("Sensor Sampling: $baselineHz Hz (fixed)")
                Text("Sync Interval: $baselineSyncSec s (fixed)")
                Text("Notifications: NORMAL (all alerts)")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ContextOS Adaptive", style = MaterialTheme.typography.titleMedium)
                Text("Sensor Sampling: ${activePolicy.sensorSamplingHz} Hz (${if (hzDeltaPct >= 0) "$hzDeltaPct% reduction" else "${-hzDeltaPct}% increase"})")
                Text("Sync Interval: ${activePolicy.syncIntervalSec} s (${"%.1f".format(syncMultiplier)}x interval)")
                Text("Notifications: ${activePolicy.notificationMode}")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Session Counters (In-Memory)", style = MaterialTheme.typography.titleMedium)
                Text("Policy Evaluations: $policyEvaluations")
                Text("Est. Sensor Samples Saved: $sensorSamplesSaved")
            }
        }
    }
}
