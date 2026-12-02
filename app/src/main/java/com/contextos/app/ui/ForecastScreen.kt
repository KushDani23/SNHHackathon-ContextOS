package com.contextos.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ForecastScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("WIP — predictor not yet wired", style = MaterialTheme.typography.titleLarge)
        Text(
            "TemporalPredictor (EMA) is implemented and unit-tested, " +
                "but PolicyEngine does not consume ForecastedContext yet.",
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
