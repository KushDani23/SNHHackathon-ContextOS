package com.contextos.app.sensors

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.contextos.app.model.RawSensorSnapshot
import kotlin.math.sqrt

/**
 * Collects accelerometer, microphone RMS, battery %, and connectivity state.
 * TODO: collect screen on/off state via DisplayManager or ACTION_SCREEN_ON/OFF.
 */
class SensorCollector(private val context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val accelBuffer = ArrayDeque<Float>(MAX_ACCEL_SAMPLES)
    private var currentHz: Int = 5
    private var isListening = false
    private var accelEventCount = 0
    private var windowStartMs = System.currentTimeMillis()
    @Volatile
    var measuredAccelHz: Float = 0f
        private set

    fun start(samplingHz: Int = currentHz) {
        currentHz = samplingHz.coerceIn(1, 50)
        val accel = accelerometer ?: return
        if (isListening) sensorManager.unregisterListener(this)
        val periodUs = (1_000_000 / currentHz).coerceAtLeast(20_000)
        sensorManager.registerListener(this, accel, periodUs)
        isListening = true
    }

    fun stop() {
        if (isListening) {
            sensorManager.unregisterListener(this)
            isListening = false
        }
    }

    fun updateSamplingRate(hz: Int) {
        val clamped = hz.coerceIn(1, 50)
        if (clamped != currentHz && isListening) {
            start(clamped)
        } else {
            currentHz = clamped
        }
    }

    fun readSnapshot(): RawSensorSnapshot {
        val accelCopy = synchronized(accelBuffer) { accelBuffer.toList() }
        val (batteryPct, isCharging) = readBatteryInfo()
        return RawSensorSnapshot(
            accelMagnitudes = accelCopy,
            micRms = readMicRmsSafely(),
            batteryPct = batteryPct,
            isCharging = isCharging,
            isNetworkGood = readConnectivityGood(),
            measuredAccelHz = measuredAccelHz,
            timestampMs = System.currentTimeMillis()
        )
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val now = System.currentTimeMillis()
        accelEventCount++
        val elapsedMs = now - windowStartMs
        if (elapsedMs >= 1000L) {
            measuredAccelHz = (accelEventCount * 1000f) / elapsedMs
            accelEventCount = 0
            windowStartMs = now
        }
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val mag = sqrt(x * x + y * y + z * z)
        synchronized(accelBuffer) {
            if (accelBuffer.size >= MAX_ACCEL_SAMPLES) {
                accelBuffer.removeFirst()
            }
            accelBuffer.addLast(mag)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun readBatteryInfo(): Pair<Int, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return pct to isCharging
    }

    private fun readConnectivityGood(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val notMeteredOrFast = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.linkDownstreamBandwidthKbps >= 1500
        return hasInternet && notMeteredOrFast
    }

    private fun readMicRmsSafely(): Float {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return 0f

        val sampleRate = 8000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return 0f

        var recorder: AudioRecord? = null
        return try {
            recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) return 0f
            val buf = ShortArray(minBuf / 2)
            recorder.startRecording()
            val read = recorder.read(buf, 0, buf.size)
            recorder.stop()
            if (read <= 0) return 0f
            var sumSq = 0.0
            for (i in 0 until read) {
                val norm = buf[i] / 32768.0
                sumSq += norm * norm
            }
            sqrt(sumSq / read).toFloat()
        } catch (_: SecurityException) {
            0f
        } catch (_: IllegalStateException) {
            0f
        } finally {
            recorder?.release()
        }
    }

    companion object {
        private const val MAX_ACCEL_SAMPLES = 32
    }
}
