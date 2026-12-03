package com.contextos.app.demo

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

/**
 * Demo App 2: Adaptive Sensor-Sampler App.
 * Displays requested policy.sensorSamplingHz vs live measured accelerometer rate.
 */
@Composable
fun DemoSensorApp(
    policy: ExecutionPolicy,
    measuredHz: Float
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Demo App 2: Adaptive Sensor Sampler", style = MaterialTheme.typography.titleLarge)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Requested Policy Rate: ${policy.sensorSamplingHz} Hz")
                Text("Measured Accelerometer Rate: ${"%.1f".format(measuredHz)} Hz")
                Text(
                    "Note: Android SensorManager treats requested period as a hint; " +
                        "hardware batching may deliver higher rates.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
