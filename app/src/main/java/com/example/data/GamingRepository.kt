package com.example.data

import com.example.data.local.ChecklistStateEntity
import com.example.data.local.GamingDao
import com.example.data.local.SensitivityPresetEntity
import com.example.data.local.TrainingProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CatalogData
import com.example.data.model.DeviceSpec
import com.example.data.model.DeviceTier
import com.example.data.model.GyroMode
import com.example.data.model.Playstyle
import com.example.data.model.SettingsCalculator
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GamingRepository(private val dao: GamingDao) {

    val profileFlow: Flow<UserProfileEntity?> = dao.observeProfile()
    val presetsFlow: Flow<List<SensitivityPresetEntity>> = dao.observePresets()
    val trainingProgressFlow: Flow<List<TrainingProgressEntity>> = dao.observeTrainingProgress()
    val checklistFlow: Flow<List<ChecklistStateEntity>> = dao.observeChecklist()

    suspend fun ensureSeeded() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(UserProfileEntity())
        }
        if (dao.countPresets() == 0) {
            dao.insertPresets(CatalogData.starterPresets())
        }
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile.copy(updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun saveCustomPreset(
        name: String,
        description: String,
        profile: UserProfileEntity,
        deviceTier: DeviceTier
    ): Long {
        val entity = SensitivityPresetEntity(
            name = name.trim(),
            description = description.trim().ifEmpty { "Custom saved configuration" },
            playstyle = profile.playstyle,
            deviceTier = deviceTier.name,
            gyroMode = profile.gyroMode,
            isBuiltIn = false,
            camTppNoScope = profile.camTppNoScope,
            camFppNoScope = profile.camFppNoScope,
            camRedDot = profile.camRedDot,
            cam2x = profile.cam2x,
            cam3x = profile.cam3x,
            cam4x = profile.cam4x,
            cam6x = profile.cam6x,
            cam8x = profile.cam8x,
            adsTppNoScope = profile.adsTppNoScope,
            adsFppNoScope = profile.adsFppNoScope,
            adsRedDot = profile.adsRedDot,
            ads2x = profile.ads2x,
            ads3x = profile.ads3x,
            ads4x = profile.ads4x,
            ads6x = profile.ads6x,
            ads8x = profile.ads8x,
            freeLookTpp = profile.freeLookTpp,
            freeLookParachute = profile.freeLookParachute,
            freeLookFpp = profile.freeLookFpp,
            gyroTppNoScope = profile.gyroTppNoScope,
            gyroFppNoScope = profile.gyroFppNoScope,
            gyroRedDot = profile.gyroRedDot,
            gyro2x = profile.gyro2x,
            gyro3x = profile.gyro3x,
            gyro4x = profile.gyro4x,
            gyro6x = profile.gyro6x,
            gyro8x = profile.gyro8x,
            adsGyroTppNoScope = profile.adsGyroTppNoScope,
            adsGyroFppNoScope = profile.adsGyroFppNoScope,
            adsGyroRedDot = profile.adsGyroRedDot,
            adsGyro2x = profile.adsGyro2x,
            adsGyro3x = profile.adsGyro3x,
            adsGyro4x = profile.adsGyro4x,
            adsGyro6x = profile.adsGyro6x,
            adsGyro8x = profile.adsGyro8x
        )
        return dao.insertPreset(entity)
    }

    suspend fun deleteCustomPreset(id: Long) {
        dao.deleteCustomPresetById(id)
    }

    suspend fun completeTrainingRoutine(routineId: String, durationMinutes: Int) {
        val today = todayKey()
        val existing = dao.getTrainingProgressOnce(routineId)
        val updated = TrainingProgressEntity(
            routineId = routineId,
            completedCount = (existing?.completedCount ?: 0) + 1,
            lastCompletedDate = today,
            totalMinutesLogged = (existing?.totalMinutesLogged ?: 0) + durationMinutes
        )
        dao.upsertTrainingProgress(updated)
    }

    suspend fun setChecklistChecked(itemId: String, checked: Boolean) {
        dao.upsertChecklistItem(ChecklistStateEntity(itemId = itemId, isChecked = checked))
    }

    suspend fun resetAllSettings(resetCustomPresets: Boolean, resetTraining: Boolean) {
        val rec = SettingsCalculator.recommend(
            tier = DeviceTier.HIGH_END,
            playstyle = Playstyle.FOUR_FINGER_CLAW,
            gyroMode = GyroMode.ALWAYS_ON
        )
        dao.upsertProfile(
            UserProfileEntity(
                id = 1,
                camTppNoScope = rec.camera.tppNoScope,
                camFppNoScope = rec.camera.fppNoScope,
                camRedDot = rec.camera.redDot,
                cam2x = rec.camera.scope2x,
                cam3x = rec.camera.scope3x,
                cam4x = rec.camera.scope4x,
                cam6x = rec.camera.scope6x,
                cam8x = rec.camera.scope8x,
                adsTppNoScope = rec.ads.tppNoScope,
                adsFppNoScope = rec.ads.fppNoScope,
                adsRedDot = rec.ads.redDot,
                ads2x = rec.ads.scope2x,
                ads3x = rec.ads.scope3x,
                ads4x = rec.ads.scope4x,
                ads6x = rec.ads.scope6x,
                ads8x = rec.ads.scope8x,
                freeLookTpp = rec.freeLook.tppCamera,
                freeLookParachute = rec.freeLook.parachuting,
                freeLookFpp = rec.freeLook.fppCamera,
                gyroTppNoScope = rec.gyro.tppNoScope,
                gyroFppNoScope = rec.gyro.fppNoScope,
                gyroRedDot = rec.gyro.redDot,
                gyro2x = rec.gyro.scope2x,
                gyro3x = rec.gyro.scope3x,
                gyro4x = rec.gyro.scope4x,
                gyro6x = rec.gyro.scope6x,
                gyro8x = rec.gyro.scope8x,
                adsGyroTppNoScope = rec.adsGyro.tppNoScope,
                adsGyroFppNoScope = rec.adsGyro.fppNoScope,
                adsGyroRedDot = rec.adsGyro.redDot,
                adsGyro2x = rec.adsGyro.scope2x,
                adsGyro3x = rec.adsGyro.scope3x,
                adsGyro4x = rec.adsGyro.scope4x,
                adsGyro6x = rec.adsGyro.scope6x,
                adsGyro8x = rec.adsGyro.scope8x
            )
        )
        dao.clearChecklist()
        if (resetCustomPresets) {
            dao.deleteAllCustomPresets()
            if (dao.countPresets() == 0) {
                dao.insertPresets(CatalogData.starterPresets())
            }
        }
        if (resetTraining) {
            dao.clearTrainingProgress()
        }
    }

    fun formatSettingsExport(profile: UserProfileEntity, device: DeviceSpec): String {
        val style = Playstyle.entries.firstOrNull { it.name == profile.playstyle }?.displayName ?: profile.playstyle
        val gyro = GyroMode.entries.firstOrNull { it.name == profile.gyroMode }?.displayName ?: profile.gyroMode
        return buildString {
            appendLine("=== PUBG Gaming Assistant Config ===")
            appendLine("Player: ${profile.playerTag} (${profile.serverRegion} | ${profile.preferredMode})")
            appendLine("Preset: ${profile.activePresetName}")
            appendLine("Device: ${device.brand} ${device.modelName} (${device.refreshRateHz}Hz | ${device.recommendedGraphics} + ${device.recommendedFrameRate})")
            appendLine("Playstyle: $style | Gyro: $gyro")
            appendLine()
            appendLine("[Camera Sensitivity]")
            appendLine("TPP No Scope: ${profile.camTppNoScope}% | FPP: ${profile.camFppNoScope}%")
            appendLine("Red Dot/Holo: ${profile.camRedDot}% | 2x: ${profile.cam2x}% | 3x: ${profile.cam3x}%")
            appendLine("4x/VSS: ${profile.cam4x}% | 6x: ${profile.cam6x}% | 8x: ${profile.cam8x}%")
            appendLine()
            appendLine("[ADS Sensitivity]")
            appendLine("TPP No Scope: ${profile.adsTppNoScope}% | FPP: ${profile.adsFppNoScope}%")
            appendLine("Red Dot/Holo: ${profile.adsRedDot}% | 2x: ${profile.ads2x}% | 3x: ${profile.ads3x}%")
            appendLine("4x/VSS: ${profile.ads4x}% | 6x: ${profile.ads6x}% | 8x: ${profile.ads8x}%")
            appendLine()
            appendLine("[Free Look]")
            appendLine("TPP: ${profile.freeLookTpp}% | Parachute: ${profile.freeLookParachute}% | FPP: ${profile.freeLookFpp}%")
            appendLine()
            appendLine("[Gyroscope Sensitivity]")
            appendLine("TPP: ${profile.gyroTppNoScope}% | FPP: ${profile.gyroFppNoScope}% | Red Dot: ${profile.gyroRedDot}%")
            appendLine("2x: ${profile.gyro2x}% | 3x: ${profile.gyro3x}% | 4x: ${profile.gyro4x}% | 6x: ${profile.gyro6x}% | 8x: ${profile.gyro8x}%")
            appendLine()
            appendLine("[ADS Gyroscope Sensitivity]")
            appendLine("TPP: ${profile.adsGyroTppNoScope}% | FPP: ${profile.adsGyroFppNoScope}% | Red Dot: ${profile.adsGyroRedDot}%")
            appendLine("2x: ${profile.adsGyro2x}% | 3x: ${profile.adsGyro3x}% | 4x: ${profile.adsGyro4x}% | 6x: ${profile.adsGyro6x}% | 8x: ${profile.adsGyro8x}%")
        }
    }

    companion object {
        fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
