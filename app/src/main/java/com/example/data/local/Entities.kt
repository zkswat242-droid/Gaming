package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val playerTag: String = "TacticalPlayer",
    val serverRegion: String = "Asia",
    val preferredMode: String = "TPP",
    val playstyle: String = "FOUR_FINGER_CLAW",
    val selectedDeviceId: String = "s24_ultra",
    val activePresetName: String = "Pro Balanced 90Hz",
    val notes: String = "Prioritize smooth frame pacing and tight 4x burst control.",
    val gyroMode: String = "ALWAYS_ON",
    // Camera sensitivity values (1..300)
    val camTppNoScope: Int = 115,
    val camFppNoScope: Int = 100,
    val camRedDot: Int = 55,
    val cam2x: Int = 36,
    val cam3x: Int = 24,
    val cam4x: Int = 18,
    val cam6x: Int = 12,
    val cam8x: Int = 10,
    // ADS sensitivity values (1..300)
    val adsTppNoScope: Int = 108,
    val adsFppNoScope: Int = 96,
    val adsRedDot: Int = 52,
    val ads2x: Int = 34,
    val ads3x: Int = 22,
    val ads4x: Int = 16,
    val ads6x: Int = 11,
    val ads8x: Int = 9,
    // Free Look sensitivity (1..300)
    val freeLookTpp: Int = 120,
    val freeLookParachute: Int = 115,
    val freeLookFpp: Int = 90,
    // Gyroscope sensitivity (1..400)
    val gyroTppNoScope: Int = 320,
    val gyroFppNoScope: Int = 300,
    val gyroRedDot: Int = 300,
    val gyro2x: Int = 250,
    val gyro3x: Int = 210,
    val gyro4x: Int = 175,
    val gyro6x: Int = 110,
    val gyro8x: Int = 80,
    // ADS Gyroscope sensitivity (1..400)
    val adsGyroTppNoScope: Int = 310,
    val adsGyroFppNoScope: Int = 290,
    val adsGyroRedDot: Int = 300,
    val adsGyro2x: Int = 245,
    val adsGyro3x: Int = 200,
    val adsGyro4x: Int = 168,
    val adsGyro6x: Int = 105,
    val adsGyro8x: Int = 78,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "sensitivity_presets")
data class SensitivityPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val playstyle: String,
    val deviceTier: String,
    val gyroMode: String,
    val isBuiltIn: Boolean = false,
    // Camera
    val camTppNoScope: Int,
    val camFppNoScope: Int,
    val camRedDot: Int,
    val cam2x: Int,
    val cam3x: Int,
    val cam4x: Int,
    val cam6x: Int,
    val cam8x: Int,
    // ADS
    val adsTppNoScope: Int,
    val adsFppNoScope: Int,
    val adsRedDot: Int,
    val ads2x: Int,
    val ads3x: Int,
    val ads4x: Int,
    val ads6x: Int,
    val ads8x: Int,
    // Free Look
    val freeLookTpp: Int,
    val freeLookParachute: Int,
    val freeLookFpp: Int,
    // Gyro
    val gyroTppNoScope: Int,
    val gyroFppNoScope: Int,
    val gyroRedDot: Int,
    val gyro2x: Int,
    val gyro3x: Int,
    val gyro4x: Int,
    val gyro6x: Int,
    val gyro8x: Int,
    // ADS Gyro
    val adsGyroTppNoScope: Int,
    val adsGyroFppNoScope: Int,
    val adsGyroRedDot: Int,
    val adsGyro2x: Int,
    val adsGyro3x: Int,
    val adsGyro4x: Int,
    val adsGyro6x: Int,
    val adsGyro8x: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "training_progress")
data class TrainingProgressEntity(
    @PrimaryKey val routineId: String,
    val completedCount: Int = 0,
    val lastCompletedDate: String = "",
    val totalMinutesLogged: Int = 0
)

@Entity(tableName = "checklist_state")
data class ChecklistStateEntity(
    @PrimaryKey val itemId: String,
    val isChecked: Boolean = false
)
