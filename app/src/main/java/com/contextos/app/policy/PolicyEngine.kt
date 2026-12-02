package com.contextos.app.policy

import android.content.Context
import com.contextos.app.model.ContextState
import org.json.JSONObject

class PolicyEngine(configJson: String) {

    private data class PolicyRule(
        val id: String,
        val match: Map<String, String>,
        val policy: ExecutionPolicy
    )

    private val defaultPolicy: ExecutionPolicy
    private val rules: List<PolicyRule>

    init {
        val root = JSONObject(configJson)
        defaultPolicy = parsePolicy(root.getJSONObject("defaultPolicy"))
        val rulesJson = root.getJSONArray("rules")
        val parsed = mutableListOf<PolicyRule>()
        for (i in 0 until rulesJson.length()) {
            val obj = rulesJson.getJSONObject(i)
            val matchObj = obj.getJSONObject("match")
            val matchMap = mutableMapOf<String, String>()
            val keys = matchObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                matchMap[key] = matchObj.getString(key)
            }
            parsed.add(
                PolicyRule(
                    id = obj.getString("id"),
                    match = matchMap,
                    policy = parsePolicy(obj.getJSONObject("policy"))
                )
            )
        }
        // Higher specificity (more matched context dimensions) wins first.
        rules = parsed.sortedByDescending { it.match.size }
    }

    fun evaluate(state: ContextState): ExecutionPolicy {
        // TODO: consume ForecastedContext once predictor is integrated.
        val stateMap = mapOf(
            "activity" to state.activity.name,
            "noise" to state.noise.name,
            "battery" to state.battery.name,
            "network" to state.network.name
        )

        val matched = rules.firstOrNull { rule ->
            rule.match.all { (dimension, expected) ->
                expected == "*" || stateMap[dimension] == expected
            }
        }
        return matched?.policy ?: defaultPolicy
    }

    private fun parsePolicy(obj: JSONObject): ExecutionPolicy {
        return ExecutionPolicy(
            sensorSamplingHz = obj.getInt("sensorSamplingHz"),
            syncIntervalSec = obj.getInt("syncIntervalSec"),
            notificationMode = NotificationMode.valueOf(obj.getString("notificationMode")),
            screenTimeoutMs = obj.getLong("screenTimeoutMs"),
            audioTtsEnabled = obj.getBoolean("audioTtsEnabled"),
            reason = obj.getString("reason")
        )
    }

    companion object {
        fun fromAssets(context: Context, assetName: String = "policies.json"): PolicyEngine {
            val json = context.assets.open(assetName).bufferedReader().use { it.readText() }
            return PolicyEngine(json)
        }
    }
}
