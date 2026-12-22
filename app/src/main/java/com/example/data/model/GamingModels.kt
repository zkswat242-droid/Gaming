package com.example.data.model

import kotlin.math.roundToInt

enum class AppDestination(val route: String, val label: String) {
    HOME("home", "Home"),
    SENSITIVITY("sensitivity", "Sens"),
    GYROSCOPE("gyroscope", "Gyro"),
    RECOIL("recoil", "Recoil"),
    DEVICE("device", "Device"),
    PROFILE("profile", "Profile")
}

enum class Playstyle(val displayName: String, val shortLabel: String, val description: String) {
    THUMB("Two-Thumb", "2-Finger", "Balanced stability and comfort for compact phone screens"),
    THREE_FINGER_CLAW("3-Finger Claw", "3-Finger", "Independent fire trigger for faster peeking and hip-fire"),
    FOUR_FINGER_CLAW("4-Finger Claw", "4-Finger", "Full ADS, crouch, jump, and peek agility for competitive play"),
    FIVE_FINGER_PRO("5-Finger+ Pro", "5-Finger", "Ultra-fast reaction layout paired with full gyroscope control")
}

enum class GyroMode(val displayName: String, val summary: String) {
    OFF("Off", "Touch-only aim. Higher ADS sensitivity recommended."),
    SCOPE_ON("Scope On", "Gyro activates while aiming down sights for recoil control."),
    ALWAYS_ON("Always On", "Full-time hip-fire tracking, CQC sprays, and scoped control.")
}

enum class DeviceTier(val label: String, val fpsLabel: String) {
    LOW_END("Entry (30–40 FPS)", "40 FPS"),
    MID_RANGE("Mid-Range (60 FPS)", "60 FPS"),
    HIGH_END("High-End (90 FPS)", "90 FPS"),
    FLAGSHIP("Flagship (120 FPS)", "120 FPS")
}

enum class SensitivityCategory(val label: String) {
    CAMERA("Camera"),
    ADS("ADS"),
    FREE_LOOK("Free Look")
}

enum class MuzzleAttachment(val label: String, val verticalMult: Float, val horizontalMult: Float) {
    NONE("No Muzzle", 1.0f, 1.0f),
    COMPENSATOR("Compensator", 0.78f, 0.80f),
    FLASH_HIDER("Flash Hider", 0.88f, 0.90f),
    SUPPRESSOR("Suppressor", 0.98f, 0.98f)
}

enum class GripAttachment(val label: String, val verticalMult: Float, val horizontalMult: Float) {
    NONE("No Grip", 1.0f, 1.0f),
    VERTICAL("Vertical", 0.82f, 0.95f),
    ANGLED("Angled", 0.96f, 0.80f),
    HALF("Half Grip", 0.86f, 0.84f),
    LIGHT("Light Grip", 0.92f, 0.92f)
}

data class ScopeValues(
    val tppNoScope: Int,
    val fppNoScope: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope3x: Int,
    val scope4x: Int,
    val scope6x: Int,
    val scope8x: Int
)

data class FreeLookValues(
    val tppCamera: Int,
    val parachuting: Int,
    val fppCamera: Int
)

data class RecommendedConfig(
    val camera: ScopeValues,
    val ads: ScopeValues,
    val freeLook: FreeLookValues,
    val gyro: ScopeValues,
    val adsGyro: ScopeValues
)

data class DeviceSpec(
    val id: String,
    val brand: String,
    val modelName: String,
    val tier: DeviceTier,
    val refreshRateHz: Int,
    val maxFpsTarget: String,
    val recommendedGraphics: String,
    val recommendedFrameRate: String,
    val recommendedAntiAliasing: String,
    val touchSamplingHz: Int,
    val thermalNote: String,
    val tips: List<String>
)

data class DeviceHardwareSnapshot(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val activeRefreshRateHz: Int,
    val supportedRefreshRates: List<Int>,
    val hasGyroscopeSensor: Boolean
)

data class WeaponPoint(val bulletIndex: Int, val xOffset: Float, val yClimb: Float)

data class WeaponProfile(
    val id: String,
    val name: String,
    val caliber: String,
    val category: String,
    val fireRateRpm: Int,
    val baseDamage: Int,
    val recoilDifficulty: String,
    val recommendedSetup: String,
    val coachingNote: String,
    val supportsGrip: Boolean,
    val baseSpray: List<WeaponPoint>
)

data class TrainingRoutine(
    val id: String,
    val title: String,
    val difficulty: String,
    val durationMinutes: Int,
    val weaponFocus: String,
    val summary: String,
    val steps: List<String>,
    val targetMetric: String
)

data class GyroGuideCard(
    val id: String,
    val title: String,
    val tag: String,
    val description: String,
    val drillTip: String
)

data class OptimizationCheckItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val impactLabel: String
)

object SettingsCalculator {
    fun recommend(tier: DeviceTier, playstyle: Playstyle, gyroMode: GyroMode): RecommendedConfig {
        val tierCamMult = when (tier) {
            DeviceTier.LOW_END -> 0.88f
            DeviceTier.MID_RANGE -> 0.96f
            DeviceTier.HIGH_END -> 1.03f
            DeviceTier.FLAGSHIP -> 1.08f
        }
        val styleMult = when (playstyle) {
            Playstyle.THUMB -> 0.92f
            Playstyle.THREE_FINGER_CLAW -> 1.00f
            Playstyle.FOUR_FINGER_CLAW -> 1.06f
            Playstyle.FIVE_FINGER_PRO -> 1.12f
        }
        // When gyro is Always On or Scope On, touch ADS can be slightly calmer for micro stability
        val adsGyroDamp = when (gyroMode) {
            GyroMode.OFF -> 1.18f
            GyroMode.SCOPE_ON -> 0.96f
            GyroMode.ALWAYS_ON -> 0.90f
        }
        val gyroTierMult = when (tier) {
            DeviceTier.LOW_END -> 0.86f
            DeviceTier.MID_RANGE -> 0.95f
            DeviceTier.HIGH_END -> 1.04f
            DeviceTier.FLAGSHIP -> 1.10f
        }

        fun c(base: Int, max: Int = 300): Int = (base * tierCamMult * styleMult).roundToInt().coerceIn(5, max)
        fun a(base: Int, max: Int = 300): Int = (base * tierCamMult * styleMult * adsGyroDamp).roundToInt().coerceIn(5, max)
        fun g(base: Int, max: Int = 400): Int = (base * gyroTierMult).roundToInt().coerceIn(10, max)

        val camera = ScopeValues(
            tppNoScope = c(112),
            fppNoScope = c(98),
            redDot = c(52),
            scope2x = c(34),
            scope3x = c(23),
            scope4x = c(17),
            scope6x = c(12),
            scope8x = c(10)
        )
        val ads = ScopeValues(
            tppNoScope = a(104),
            fppNoScope = a(94),
            redDot = a(50),
            scope2x = a(33),
            scope3x = a(22),
            scope4x = a(16),
            scope6x = a(11),
            scope8x = a(9)
        )
        val freeLook = FreeLookValues(
            tppCamera = (118 * styleMult).roundToInt().coerceIn(40, 220),
            parachuting = (112 * styleMult).roundToInt().coerceIn(40, 220),
            fppCamera = (88 * styleMult).roundToInt().coerceIn(40, 200)
        )
        val gyroBase = if (gyroMode == GyroMode.OFF) 0.55f else 1.0f
        val gyro = ScopeValues(
            tppNoScope = (g(315) * gyroBase).roundToInt().coerceIn(10, 400),
            fppNoScope = (g(295) * gyroBase).roundToInt().coerceIn(10, 400),
            redDot = (g(290) * gyroBase).roundToInt().coerceIn(10, 400),
            scope2x = (g(245) * gyroBase).roundToInt().coerceIn(10, 400),
            scope3x = (g(205) * gyroBase).roundToInt().coerceIn(10, 400),
            scope4x = (g(170) * gyroBase).roundToInt().coerceIn(10, 400),
            scope6x = (g(112) * gyroBase).roundToInt().coerceIn(10, 400),
            scope8x = (g(78) * gyroBase).roundToInt().coerceIn(10, 400)
        )
        val adsGyro = ScopeValues(
            tppNoScope = (g(305) * gyroBase).roundToInt().coerceIn(10, 400),
            fppNoScope = (g(285) * gyroBase).roundToInt().coerceIn(10, 400),
            redDot = (g(295) * gyroBase).roundToInt().coerceIn(10, 400),
            scope2x = (g(240) * gyroBase).roundToInt().coerceIn(10, 400),
            scope3x = (g(198) * gyroBase).roundToInt().coerceIn(10, 400),
            scope4x = (g(164) * gyroBase).roundToInt().coerceIn(10, 400),
            scope6x = (g(104) * gyroBase).roundToInt().coerceIn(10, 400),
            scope8x = (g(74) * gyroBase).roundToInt().coerceIn(10, 400)
        )

        return RecommendedConfig(camera, ads, freeLook, gyro, adsGyro)
    }
}
