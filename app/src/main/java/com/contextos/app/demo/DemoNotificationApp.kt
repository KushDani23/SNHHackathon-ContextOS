package com.contextos.app.demo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.contextos.app.policy.ExecutionPolicy
import com.contextos.app.policy.NotificationMode
import java.util.Locale

class NotificationDemoController(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "ContextOS Demo Alerts",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ttsReady = true
            }
        }
    }

    fun dispatchSampleNotification(
        title: String,
        body: String,
        isImportant: Boolean,
        policy: ExecutionPolicy
    ): String {
        return when (policy.notificationMode) {
            NotificationMode.SILENT -> "Suppressed (mode=SILENT): $title"
            NotificationMode.IMPORTANT_ONLY -> {
                if (!isImportant) {
                    "Deferred non-urgent alert (mode=IMPORTANT_ONLY): $title"
                } else {
                    postAndSpeak(title, body, policy.audioTtsEnabled)
                }
            }
            NotificationMode.NORMAL -> postAndSpeak(title, body, policy.audioTtsEnabled)
        }
    }

    private fun postAndSpeak(title: String, body: String, useTts: Boolean): String {
        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (canPost) {
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            notificationManager.notify(notifId++, notification)
        }

        if (useTts && ttsReady) {
            tts?.speak("$title. $body", TextToSpeech.QUEUE_FLUSH, null, "ctx_tts")
        }

        val ttsNote = if (useTts) " + TTS" else ""
        val permNote = if (canPost) "" else " (no POST_NOTIFICATIONS perm)"
        return "Delivered$ttsNote$permNote: $title"
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }

    companion object {
        private const val CHANNEL_ID = "contextos_demo_channel"
        private var notifId = 100
    }
}

@Composable
fun DemoNotificationApp(policy: ExecutionPolicy) {
    val context = LocalContext.current
    val controller = remember { NotificationDemoController(context) }
    var lastOutcome by remember { mutableStateOf("Tap a button to test policy-aware alerts.") }

    DisposableEffect(Unit) {
        onDispose { controller.shutdown() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Demo App 1: Policy-Aware Notifications", style = MaterialTheme.typography.titleLarge)
        Text("Active Mode: ${policy.notificationMode} | TTS: ${policy.audioTtsEnabled}")

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                lastOutcome = controller.dispatchSampleNotification(
                    title = "Social Update",
                    body = "Alex liked your photo.",
                    isImportant = false,
                    policy = policy
                )
            }
        ) {
            Text("Send Normal Notification")
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                lastOutcome = controller.dispatchSampleNotification(
                    title = "Urgent Calendar Alert",
                    body = "Hackathon demo starts in 5 minutes.",
                    isImportant = true,
                    policy = policy
                )
            }
        ) {
            Text("Send Important Notification")
        }

        Text("Outcome: $lastOutcome", style = MaterialTheme.typography.bodyMedium)
    }
}
