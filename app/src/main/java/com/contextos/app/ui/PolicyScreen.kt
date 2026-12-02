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
fun PolicyScreen(policy: ExecutionPolicy) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Active Execution Policy", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("sensorSamplingHz: ${policy.sensorSamplingHz} Hz (applied)")
                Text("notificationMode: ${policy.notificationMode} (applied)")
                Text("audioTtsEnabled: ${policy.audioTtsEnabled} (applied in demo)")
                Text("syncIntervalSec: ${policy.syncIntervalSec} s (TODO: WorkManager)")
                Text("screenTimeoutMs: ${policy.screenTimeoutMs} ms (TODO: System settings)")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Explanation", style = MaterialTheme.typography.titleMedium)
                Text(policy.reason)
            }
        }
    }
}
