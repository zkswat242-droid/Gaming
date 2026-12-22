package com.example.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import com.example.data.model.DeviceHardwareSnapshot
import kotlin.math.roundToInt

/**
 * Zero-permission read-only hardware inspector using standard Android APIs.
 */
object DeviceHardwareReader {
    fun readSnapshot(context: Context): DeviceHardwareSnapshot {
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val defaultDisplay = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val activeHz = defaultDisplay?.refreshRate?.roundToInt() ?: 60
        val supportedRates = defaultDisplay?.supportedModes
            ?.map { it.refreshRate.roundToInt() }
            ?.distinct()
            ?.sorted()
            ?.ifEmpty { listOf(activeHz) }
            ?: listOf(activeHz)

        val sensorManager = context.getSystemService(SensorManager::class.java)
        val hasGyro = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null

        return DeviceHardwareSnapshot(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            activeRefreshRateHz = activeHz,
            supportedRefreshRates = supportedRates,
            hasGyroscopeSensor = hasGyro
        )
    }
}
