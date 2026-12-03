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
import com.contextos.app.model.ForecastedContext

@Composable
fun ForecastScreen(forecast: ForecastedContext) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Context Forecast (EMA Preview)", style = MaterialTheme.typography.titleLarge)
        Text(
            "WIP — predictor computes EMA from recent samples, but PolicyEngine does not consume ForecastedContext yet.",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Samples in Window: ${forecast.sampleCount}")
                Text("Predicted Accel StdDev: ${"%.2f".format(forecast.predictedAccelStdDev)}")
                Text("Predicted Mic RMS: ${"%.4f".format(forecast.predictedMicRms)}")
                Text("Predicted Battery: ${"%.1f".format(forecast.predictedBatteryPct)}%")
                Text("Predicted Network Score: ${"%.2f".format(forecast.predictedNetworkScore)}")
            }
        }
    }
}
