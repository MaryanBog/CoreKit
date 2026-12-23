package com.lockrion.corekit.tools.measurement
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
@Composable actual fun measurementReading(mode: Int): MeasurementReading = MeasurementReading()
@Composable actual fun pixelsPerMillimeter(): Float = LocalDensity.current.density * 160f / 25.4f
