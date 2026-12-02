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
import com.contextos.app.model.ContextFeatures
import com.contextos.app.model.ContextState

@Composable
fun LiveContextScreen(
    features: ContextFeatures,
    state: ContextState,
    simulatorOverrideActive: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Live Context", style = MaterialTheme.typography.titleLarge)

        if (simulatorOverrideActive) {
            Text(
                "Simulator override is ON — real sensors are bypassed.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Raw Features", style = MaterialTheme.typography.titleMedium)
                Text("Accel StdDev: ${"%.2f".format(features.accelStdDev)}")
                Text("Mic RMS: ${"%.4f".format(features.micRms)}")
                Text("Battery: ${features.batteryPct}%")
                Text("Network Good: ${features.isNetworkGood}")
                Text("Screen State: TODO (not collected)")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Classified ContextState", style = MaterialTheme.typography.titleMedium)
                Text("Activity: ${state.activity}")
                Text("Noise: ${state.noise}")
                Text("Battery: ${state.battery}")
                Text("Network: ${state.network}")
            }
        }
    }
}
