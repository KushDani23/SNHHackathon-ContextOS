package com.contextos.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.contextos.app.context.ContextClassifier
import com.contextos.app.context.ContextHistoryStore
import com.contextos.app.context.TemporalPredictor
import com.contextos.app.demo.DemoNotificationApp
import com.contextos.app.demo.DemoSensorApp
import com.contextos.app.model.ActivityState
import com.contextos.app.model.BatteryState
import com.contextos.app.model.ContextFeatures
import com.contextos.app.model.ContextState
import com.contextos.app.model.NetworkState
import com.contextos.app.model.NoiseState
import com.contextos.app.policy.PolicyApplicator
import com.contextos.app.policy.PolicyEngine
import com.contextos.app.sensors.FeatureExtractor
import com.contextos.app.sensors.SensorCollector
import com.contextos.app.ui.ForecastScreen
import com.contextos.app.ui.LiveContextScreen
import com.contextos.app.ui.MetricsScreen
import com.contextos.app.ui.PolicyScreen
import com.contextos.app.ui.SimulatorScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var sensorCollector: SensorCollector
    private val featureExtractor = FeatureExtractor()
    private val classifier = ContextClassifier()
    private val historyStore = ContextHistoryStore()
    private val temporalPredictor = TemporalPredictor()
    private lateinit var policyEngine: PolicyEngine
    private lateinit var policyApplicator: PolicyApplicator

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Degrade silently if denied */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorCollector = SensorCollector(this)
        policyEngine = PolicyEngine.fromAssets(this)
        policyApplicator = PolicyApplicator(sensorCollector)

        requestMinimalPermissions()

        setContent {
            MaterialTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("Simulator", "Live", "Policy", "Forecast", "Metrics", "Notif Demo", "Sensor Demo")

                var simulatorEnabled by remember { mutableStateOf(true) }
                var simBattery by remember { mutableFloatStateOf(80f) }
                var simNoise by remember { mutableFloatStateOf(40f) }
                var simNetwork by remember { mutableFloatStateOf(85f) }
                var simWalking by remember { mutableStateOf(false) }

                var liveFeatures by remember { mutableStateOf(ContextFeatures()) }
                var activeState by remember { mutableStateOf(ContextState()) }
                var activePolicy by remember { mutableStateOf(policyEngine.evaluate(activeState)) }
                var forecast by remember { mutableStateOf(temporalPredictor.predict(emptyList())) }
                var measuredHz by remember { mutableFloatStateOf(0f) }
                var policyEvaluations by remember { mutableIntStateOf(0) }
                var sensorSamplesSaved by remember { mutableIntStateOf(0) }

                LaunchedEffect(
                    simulatorEnabled,
                    simBattery,
                    simNoise,
                    simNetwork,
                    simWalking
                ) {
                    if (simulatorEnabled) {
                        val simState = ContextState(
                            activity = if (simWalking) ActivityState.WALKING else ActivityState.STATIONARY,
                            noise = if (simNoise >= 65f) NoiseState.NOISY else NoiseState.QUIET,
                            battery = if (simBattery <= 20f) BatteryState.LOW else BatteryState.NORMAL,
                            network = if (simNetwork >= 40f) NetworkState.GOOD else NetworkState.POOR
                        )
                        activeState = simState
                        val policy = policyEngine.evaluate(simState)
                        activePolicy = policy
                        policyApplicator.apply(policy)
                        measuredHz = sensorCollector.measuredAccelHz
                        policyEvaluations++
                        if (policy.sensorSamplingHz < 5) {
                            sensorSamplesSaved += (5 - policy.sensorSamplingHz)
                        }
                    } else {
                        while (!simulatorEnabled) {
                            val raw = sensorCollector.readSnapshot()
                            val features = featureExtractor.extract(raw)
                            historyStore.add(features)
                            forecast = temporalPredictor.predict(historyStore.recent())
                            val state = classifier.classify(features)
                            val policy = policyEngine.evaluate(state)
                            liveFeatures = features
                            activeState = state
                            activePolicy = policy
                            measuredHz = raw.measuredAccelHz
                            policyApplicator.apply(policy)
                            policyEvaluations++
                            if (policy.sensorSamplingHz < 5) {
                                sensorSamplesSaved += (5 - policy.sensorSamplingHz)
                            }
                            delay(1000L)
                        }
                    }
                }

                Scaffold { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        ScrollableTabRow(selectedTabIndex = selectedTab) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title) }
                                )
                            }
                        }

                        when (selectedTab) {
                            0 -> SimulatorScreen(
                                simulatorEnabled = simulatorEnabled,
                                onSimulatorEnabledChange = { simulatorEnabled = it },
                                batteryPct = simBattery,
                                onBatteryChange = { simBattery = it },
                                noiseLevel = simNoise,
                                onNoiseChange = { simNoise = it },
                                networkQuality = simNetwork,
                                onNetworkChange = { simNetwork = it },
                                walkingEnabled = simWalking,
                                onWalkingChange = { simWalking = it },
                                activeState = activeState,
                                activePolicy = activePolicy
                            )
                            1 -> LiveContextScreen(
                                features = liveFeatures,
                                state = activeState,
                                simulatorOverrideActive = simulatorEnabled
                            )
                            2 -> PolicyScreen(policy = activePolicy)
                            3 -> ForecastScreen(forecast = forecast)
                            4 -> MetricsScreen(
                                activePolicy = activePolicy,
                                policyEvaluations = policyEvaluations,
                                sensorSamplesSaved = sensorSamplesSaved
                            )
                            5 -> DemoNotificationApp(policy = activePolicy)
                            6 -> DemoSensorApp(policy = activePolicy, measuredHz = measuredHz)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sensorCollector.start()
    }

    override fun onPause() {
        super.onPause()
        sensorCollector.stop()
    }

    private fun requestMinimalPermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        // TODO: ACTIVITY_RECOGNITION intentionally not requested in this build
        permissionLauncher.launch(perms.toTypedArray())
    }
}
