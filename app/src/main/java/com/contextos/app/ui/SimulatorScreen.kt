package com.contextos.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.contextos.app.model.ActivityState
import com.contextos.app.model.ContextState
import com.contextos.app.policy.ExecutionPolicy

@Composable
fun SimulatorScreen(
    simulatorEnabled: Boolean,
    onSimulatorEnabledChange: (Boolean) -> Unit,
    batteryPct: Float,
    onBatteryChange: (Float) -> Unit,
    noiseLevel: Float,
    onNoiseChange: (Float) -> Unit,
    networkQuality: Float,
    onNetworkChange: (Float) -> Unit,
    walkingEnabled: Boolean,
    onWalkingChange: (Boolean) -> Unit,
    activeState: ContextState,
    activePolicy: ExecutionPolicy
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Context Simulator (Demo Path)", style = MaterialTheme.typography.titleLarge)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Override Real Sensors")
            Switch(checked = simulatorEnabled, onCheckedChange = onSimulatorEnabledChange)
        }

        HorizontalDivider()

        Text("Battery: ${batteryPct.toInt()}% (${activeState.battery})")
        Slider(
            value = batteryPct,
            onValueChange = onBatteryChange,
            valueRange = 0f..100f
        )

        Text("Ambient Noise: ${noiseLevel.toInt()} dB (${activeState.noise})")
        Slider(
            value = noiseLevel,
            onValueChange = onNoiseChange,
            valueRange = 20f..100f
        )

        Text("Network Quality: ${networkQuality.toInt()}% (${activeState.network})")
        Slider(
            value = networkQuality,
            onValueChange = onNetworkChange,
            valueRange = 0f..100f
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Activity: ${if (walkingEnabled) ActivityState.WALKING else ActivityState.STATIONARY}")
            Switch(checked = walkingEnabled, onCheckedChange = onWalkingChange)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resulting Policy", style = MaterialTheme.typography.titleMedium)
                Text("Notification Mode: ${activePolicy.notificationMode}")
                Text("Sensor Sampling: ${activePolicy.sensorSamplingHz} Hz")
                Text("Sync Interval: ${activePolicy.syncIntervalSec} s")
                Text("Screen Timeout: ${activePolicy.screenTimeoutMs / 1000} s")
                Text("Audio TTS: ${activePolicy.audioTtsEnabled}")
                Text("Reason: ${activePolicy.reason}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
