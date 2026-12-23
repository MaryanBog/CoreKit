package com.lockrion.corekit.tools.measurement

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable actual fun pixelsPerMillimeter(): Float = LocalContext.current.resources.displayMetrics.xdpi.takeIf { it.isFinite() && it > 0 }?.div(25.4f) ?: 6.3f

@Composable actual fun measurementReading(mode: Int): MeasurementReading {
    val context = LocalContext.current
    var reading by remember(mode) { mutableStateOf(MeasurementReading()) }
    DisposableEffect(context, mode) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(if (mode == 0) Sensor.TYPE_ROTATION_VECTOR else Sensor.TYPE_GAME_ROTATION_VECTOR) ?: if (mode == 1) manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) else null
        var accurate = false
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { accurate = accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM }
            override fun onSensorChanged(event: SensorEvent) {
                val matrix = FloatArray(9); val angles = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(matrix, event.values)
                SensorManager.getOrientation(matrix, angles)
                fun degrees(v: Float) = Math.toDegrees(v.toDouble()).toFloat()
                reading = MeasurementReading((degrees(angles[0])+360f)%360f, degrees(angles[1]), degrees(angles[2]), accurate)
            }
        }
        if (mode != 2 && sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }
    return reading
}
