package com.northfield.ridgepitch.superpower

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LivePitchReading(
    val degrees: Double = 26.6,
    val risePer12: Double = 6.0,
    val hasHardwareSensor: Boolean = false,
)

class PitchSensorController(context: Context) : SensorEventListener {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gravitySensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var smoothedDegrees = 26.6
    private val _reading = MutableStateFlow(
        LivePitchReading(hasHardwareSensor = gravitySensor != null),
    )
    val reading: StateFlow<LivePitchReading> = _reading.asStateFlow()

    fun start() {
        val sensor = gravitySensor ?: return
        sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values.getOrNull(0)?.toDouble() ?: return
        val y = event.values.getOrNull(1)?.toDouble() ?: return
        val z = event.values.getOrNull(2)?.toDouble() ?: return

        val horizMag = sqrt(x * x + z * z).coerceAtLeast(0.001)
        val rawDeg = abs(Math.toDegrees(atan2(abs(z), abs(y))).takeIf { !it.isNaN() } ?: 26.6)
        val tiltFromHorizontal = abs(90.0 - Math.toDegrees(atan2(abs(y), horizMag)))
        val measured = ((rawDeg + tiltFromHorizontal) / 2.0).coerceIn(5.0, 60.0)
        smoothedDegrees = smoothedDegrees * 0.8 + measured * 0.2
        _reading.value = LivePitchReading(
            degrees = smoothedDegrees,
            risePer12 = RoofTakeoffEngine.degreesToRisePer12(smoothedDegrees),
            hasHardwareSensor = true,
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
