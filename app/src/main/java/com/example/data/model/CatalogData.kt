package com.example.data.model

import com.example.data.local.SensitivityPresetEntity

object CatalogData {

    val serverRegions = listOf(
        "Asia", "Europe", "North America", "KRJP", "Middle East", "South America"
    )

    val devices = listOf(
        DeviceSpec(
            id = "rog_phone_8",
            brand = "ASUS",
            modelName = "ROG Phone 8",
            tier = DeviceTier.FLAGSHIP,
            refreshRateHz = 165,
            maxFpsTarget = "120 FPS (Ultra Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra Extreme",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 720,
            thermalNote = "Excellent sustained stability with X-Mode thermal profile.",
            tips = listOf(
                "Lock display refresh rate at 120Hz or 165Hz inside Game Genie.",
                "Disable auto-brightness to keep enemy contrast consistent in grass.",
                "Keep charging bypass enabled during long scrim sessions."
            )
        ),
        DeviceSpec(
            id = "s24_ultra",
            brand = "Samsung",
            modelName = "Galaxy S24 Ultra",
            tier = DeviceTier.FLAGSHIP,
            refreshRateHz = 120,
            maxFpsTarget = "120 FPS (Ultra Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra Extreme",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 240,
            thermalNote = "Vapor chamber holds steady frames; remove thick cases during ranked.",
            tips = listOf(
                "Set Motion Smoothness to Adaptive (120Hz) for crisp camera pans.",
                "Switch Game Booster to Performance mode for lower input latency.",
                "Reduce shadows to maximize visual clarity on indoor peeks."
            )
        ),
        DeviceSpec(
            id = "iqoo_12",
            brand = "iQOO",
            modelName = "iQOO 12",
            tier = DeviceTier.FLAGSHIP,
            refreshRateHz = 144,
            maxFpsTarget = "120 FPS (Ultra Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra Extreme",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 300,
            thermalNote = "Strong sustained peak FPS with dedicated Q1 display chip.",
            tips = listOf(
                "Turn on Monster Mode only when ambient room temperature is cool.",
                "Enable Game Frame Rate Priority for steady 1% lows.",
                "Keep Gyroscope calibrated on a flat table before tournaments."
            )
        ),
        DeviceSpec(
            id = "oneplus_12",
            brand = "OnePlus",
            modelName = "OnePlus 12",
            tier = DeviceTier.FLAGSHIP,
            refreshRateHz = 120,
            maxFpsTarget = "120 FPS (Ultra Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra Extreme",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 240,
            thermalNote = "Dual cryo cooling handles consecutive classic matches smoothly.",
            tips = listOf(
                "Choose High refresh rate per-app for PUBG Mobile.",
                "Turn off HyperBoost background sync popups via Pro Gamer Mode.",
                "Use Colorful graphics style for easier target spotting."
            )
        ),
        DeviceSpec(
            id = "iphone_15_pro",
            brand = "Apple",
            modelName = "iPhone 15 Pro Max",
            tier = DeviceTier.FLAGSHIP,
            refreshRateHz = 120,
            maxFpsTarget = "120 FPS (ProMotion)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra Extreme",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 240,
            thermalNote = "Reference profile for comparing sensitivity with iOS squadmates.",
            tips = listOf(
                "Use Guided Access to prevent accidental home bar swipes.",
                "Keep Low Power Mode off so ProMotion stays at 120Hz.",
                "Lower screen brightness to ~75% in warm rooms to avoid throttling."
            )
        ),
        DeviceSpec(
            id = "xiaomi_14_ultra",
            brand = "Xiaomi",
            modelName = "Xiaomi 14 Ultra",
            tier = DeviceTier.HIGH_END,
            refreshRateHz = 120,
            maxFpsTarget = "90 FPS (Extreme+)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "90 FPS",
            recommendedAntiAliasing = "2x",
            touchSamplingHz = 240,
            thermalNote = "Smooth 90 FPS baseline; ideal for consistent thermal headroom.",
            tips = listOf(
                "Add game to Game Turbo and lock touch sensitivity slider high.",
                "Keep background apps cleared before dropping into hot zones.",
                "Enable Classic or Colorful style with Shadows off."
            )
        ),
        DeviceSpec(
            id = "poco_f6_pro",
            brand = "POCO",
            modelName = "POCO F6 Pro",
            tier = DeviceTier.HIGH_END,
            refreshRateHz = 120,
            maxFpsTarget = "90 FPS (Extreme+)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "90 FPS",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 480,
            thermalNote = "Great touch response for rapid claw peeking and crouch-sprays.",
            tips = listOf(
                "Set touch sampling boost on inside Game Turbo settings.",
                "Use Close anti-aliasing during final zones for zero frame drops.",
                "Disable auto-adjust graphics in-game so resolution stays sharp."
            )
        ),
        DeviceSpec(
            id = "pixel_9_pro",
            brand = "Google",
            modelName = "Pixel 9 Pro",
            tier = DeviceTier.HIGH_END,
            refreshRateHz = 120,
            maxFpsTarget = "90 FPS / 60 FPS Stable",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Extreme",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 240,
            thermalNote = "60 FPS Extreme delivers rock-solid thermal stability over long sessions.",
            tips = listOf(
                "Enable Game Dashboard Do Not Disturb mode.",
                "Ensure Smooth Display is enabled in Display settings.",
                "Disable Adaptive Brightness during ranked sessions."
            )
        ),
        DeviceSpec(
            id = "moto_edge_50",
            brand = "Motorola",
            modelName = "Edge 50 Pro",
            tier = DeviceTier.MID_RANGE,
            refreshRateHz = 144,
            maxFpsTarget = "60 FPS (Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Extreme",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 360,
            thermalNote = "High refresh panel keeps menu navigation and aiming snappy.",
            tips = listOf(
                "Stick to Smooth + Extreme for consistent frame pacing.",
                "Turn off vibration feedback and haptic alerts while playing.",
                "Avoid charging with turbo brick mid-match."
            )
        ),
        DeviceSpec(
            id = "galaxy_a55",
            brand = "Samsung",
            modelName = "Galaxy A55 5G",
            tier = DeviceTier.MID_RANGE,
            refreshRateHz = 120,
            maxFpsTarget = "60 FPS (Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Extreme",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 180,
            thermalNote = "Balanced mid-tier performer; prioritize Smooth graphics.",
            tips = listOf(
                "Turn off Auto-adjust graphics to prevent sudden blur.",
                "Close social apps from recents before launching PUBG.",
                "Keep device brightness comfortable around 65–75%."
            )
        ),
        DeviceSpec(
            id = "redmi_note_13",
            brand = "Redmi",
            modelName = "Note 13 Pro",
            tier = DeviceTier.MID_RANGE,
            refreshRateHz = 120,
            maxFpsTarget = "60 FPS (Extreme)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Extreme",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 216,
            thermalNote = "Solid 60 FPS when graphics are kept on Smooth.",
            tips = listOf(
                "Free at least 4GB storage so shader caching stays fast.",
                "Disable HD audio packs if experiencing brief audio stutters.",
                "Play on stable Wi-Fi or low-latency 5G band."
            )
        ),
        DeviceSpec(
            id = "budget_entry",
            brand = "Generic",
            modelName = "Entry Device (30–40 FPS)",
            tier = DeviceTier.LOW_END,
            refreshRateHz = 60,
            maxFpsTarget = "40 FPS (Ultra)",
            recommendedGraphics = "Smooth",
            recommendedFrameRate = "Ultra",
            recommendedAntiAliasing = "Close",
            touchSamplingHz = 120,
            thermalNote = "Focus on thermal control and predictable touch sensitivity.",
            tips = listOf(
                "Set Graphics to Smooth, Shadows Off, Anti-Aliasing Close.",
                "Disable battery saver only during play; monitor warmth.",
                "Prefer lower camera sensitivity to avoid jitter on 60Hz panels."
            )
        )
    )

    val weapons = listOf(
        WeaponProfile(
            id = "m416",
            name = "M416",
            caliber = "5.56mm",
            category = "AR",
            fireRateRpm = 700,
            baseDamage = 40,
            recoilDifficulty = "Easy",
            recommendedSetup = "Compensator • Vertical / Half Grip • Tactical Stock",
            coachingNote = "Gold standard for 4x/6x-to-3x sprays. Gentle linear vertical climb with minimal side kick after bullet 12.",
            supportsGrip = true,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, 0.04f, 0.10f),
                WeaponPoint(6, -0.06f, 0.22f),
                WeaponPoint(9, 0.09f, 0.35f),
                WeaponPoint(12, 0.14f, 0.48f),
                WeaponPoint(15, 0.05f, 0.60f),
                WeaponPoint(18, -0.10f, 0.71f),
                WeaponPoint(21, -0.04f, 0.80f),
                WeaponPoint(25, 0.11f, 0.89f),
                WeaponPoint(30, 0.02f, 0.96f)
            )
        ),
        WeaponProfile(
            id = "akm",
            name = "AKM",
            caliber = "7.62mm",
            category = "AR",
            fireRateRpm = 600,
            baseDamage = 47,
            recoilDifficulty = "Hard",
            recommendedSetup = "Compensator • Red Dot / Holo",
            coachingNote = "Heavy vertical punch in first 8 bullets. Fire controlled 6–10 round bursts past 40 meters.",
            supportsGrip = false,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, 0.08f, 0.15f),
                WeaponPoint(6, -0.14f, 0.31f),
                WeaponPoint(9, 0.21f, 0.47f),
                WeaponPoint(12, 0.32f, 0.61f),
                WeaponPoint(15, 0.18f, 0.74f),
                WeaponPoint(18, -0.22f, 0.84f),
                WeaponPoint(21, -0.30f, 0.92f),
                WeaponPoint(25, 0.24f, 0.97f),
                WeaponPoint(30, 0.35f, 1.00f)
            )
        ),
        WeaponProfile(
            id = "beryl_m762",
            name = "Beryl M762",
            caliber = "7.62mm",
            category = "AR",
            fireRateRpm = 698,
            baseDamage = 44,
            recoilDifficulty = "Hard",
            recommendedSetup = "Compensator • Vertical Grip • Red Dot",
            coachingNote = "Highest close-range AR DPS with steep vertical jump. Pair high 3x/Red Dot gyro pull-down with crouch.",
            supportsGrip = true,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, -0.05f, 0.16f),
                WeaponPoint(6, 0.12f, 0.33f),
                WeaponPoint(9, -0.18f, 0.49f),
                WeaponPoint(12, 0.24f, 0.64f),
                WeaponPoint(15, 0.30f, 0.76f),
                WeaponPoint(18, 0.08f, 0.86f),
                WeaponPoint(21, -0.24f, 0.93f),
                WeaponPoint(25, -0.18f, 0.98f),
                WeaponPoint(30, 0.22f, 1.00f)
            )
        ),
        WeaponProfile(
            id = "aug_a3",
            name = "AUG A3",
            caliber = "5.56mm",
            category = "AR",
            fireRateRpm = 720,
            baseDamage = 41,
            recoilDifficulty = "Medium",
            recommendedSetup = "Compensator • Vertical / Angled Grip",
            coachingNote = "Fast velocity and forgiving horizontal drift. Exceptional for tracking sprinting targets and vehicles.",
            supportsGrip = true,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, 0.03f, 0.11f),
                WeaponPoint(6, -0.04f, 0.24f),
                WeaponPoint(9, 0.07f, 0.37f),
                WeaponPoint(12, 0.10f, 0.49f),
                WeaponPoint(15, -0.05f, 0.61f),
                WeaponPoint(18, -0.12f, 0.72f),
                WeaponPoint(21, 0.06f, 0.81f),
                WeaponPoint(25, 0.13f, 0.89f),
                WeaponPoint(30, -0.03f, 0.95f)
            )
        ),
        WeaponProfile(
            id = "scar_l",
            name = "SCAR-L",
            caliber = "5.56mm",
            category = "AR",
            fireRateRpm = 625,
            baseDamage = 41,
            recoilDifficulty = "Easy",
            recommendedSetup = "Compensator • Half Grip • 3x / 4x",
            coachingNote = "Slower fire rate makes recoil pull-down effortless for newer players perfecting sustained tracking.",
            supportsGrip = true,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, -0.02f, 0.09f),
                WeaponPoint(6, 0.05f, 0.20f),
                WeaponPoint(9, -0.07f, 0.32f),
                WeaponPoint(12, 0.09f, 0.44f),
                WeaponPoint(15, 0.04f, 0.56f),
                WeaponPoint(18, -0.08f, 0.67f),
                WeaponPoint(21, -0.02f, 0.76f),
                WeaponPoint(25, 0.07f, 0.84f),
                WeaponPoint(30, 0.01f, 0.91f)
            )
        ),
        WeaponProfile(
            id = "ump45",
            name = "UMP45",
            caliber = ".45 ACP",
            category = "SMG",
            fireRateRpm = 666,
            baseDamage = 42,
            recoilDifficulty = "Very Easy",
            recommendedSetup = "Compensator • Laser Sight / Vertical Grip",
            coachingNote = "Laser-tight hip-fire and predictable vertical pattern. Great warmup rifle for wrist calibration.",
            supportsGrip = true,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, 0.02f, 0.07f),
                WeaponPoint(6, -0.03f, 0.16f),
                WeaponPoint(9, 0.04f, 0.25f),
                WeaponPoint(12, 0.06f, 0.34f),
                WeaponPoint(15, -0.02f, 0.43f),
                WeaponPoint(18, -0.05f, 0.51f),
                WeaponPoint(21, 0.02f, 0.59f),
                WeaponPoint(25, 0.05f, 0.67f),
                WeaponPoint(30, 0.00f, 0.74f)
            )
        ),
        WeaponProfile(
            id = "groza",
            name = "Groza",
            caliber = "7.62mm",
            category = "AR",
            fireRateRpm = 750,
            baseDamage = 47,
            recoilDifficulty = "Hard",
            recommendedSetup = "Suppressor • Red Dot",
            coachingNote = "Crate monster with brutal CQC shred. Pull steadily downward for first 12 bullets; keep engagements under 35m.",
            supportsGrip = false,
            baseSpray = listOf(
                WeaponPoint(1, 0.0f, 0.0f),
                WeaponPoint(3, -0.09f, 0.15f),
                WeaponPoint(6, 0.16f, 0.30f),
                WeaponPoint(9, -0.22f, 0.45f),
                WeaponPoint(12, 0.27f, 0.59f),
                WeaponPoint(15, 0.19f, 0.72f),
                WeaponPoint(18, -0.26f, 0.82f),
                WeaponPoint(21, -0.18f, 0.90f),
                WeaponPoint(25, 0.28f, 0.96f),
                WeaponPoint(30, -0.12f, 1.00f)
            )
        )
    )

    val trainingRoutines = listOf(
        TrainingRoutine(
            id = "warmup_10",
            title = "10-Min Daily Calibration",
            difficulty = "Beginner",
            durationMinutes = 10,
            weaponFocus = "M416 • Red Dot & 3x",
            summary = "Wake up wrist muscles and dial in vertical recoil pull-down before ranked matches.",
            steps = listOf(
                "Fire 3 full magazines without attachments at the 30m target wall.",
                "Equip Compensator + Vertical Grip; keep 25+ bullets inside inner ring.",
                "Strafe left-right while maintaining Red Dot tracking on moving dummies.",
                "End with 10 quick ADS flicks between adjacent range plates."
            ),
            targetMetric = "75%+ chest grouping at 30m"
        ),
        TrainingRoutine(
            id = "spray_transfer",
            title = "Rapid Spray Transfer",
            difficulty = "Intermediate",
            durationMinutes = 8,
            weaponFocus = "AUG A3 / M416 • Red Dot",
            summary = "Build smooth horizontal snapping between two or three close targets in one magazine.",
            steps = listOf(
                "Stand 20m in front of 3 side-by-side training silhouettes.",
                "Fire 8 bullets on target A, transfer smoothly to target B, finish on C.",
                "Do not lift firing thumb during transitions; guide with gyro tilt.",
                "Repeat 5 clean sets crouching, then 5 sets standing."
            ),
            targetMetric = "3 knock-equivalents per mag"
        ),
        TrainingRoutine(
            id = "mid_range_4x",
            title = "4x / 6x-to-3x Burst Control",
            difficulty = "Pro",
            durationMinutes = 12,
            weaponFocus = "M416 / SCAR-L • 4x Scope",
            summary = "Master mid-range knockdowns against peeking players behind rocks and trees.",
            steps = listOf(
                "Take position at 75m and crouch before opening fire.",
                "Fire 10-round bursts strictly aiming at upper chest level.",
                "Switch immediately to prone for 100m long sprays and note reduced kick.",
                "Alternate lean-left and lean-right peeks between every burst."
            ),
            targetMetric = "60%+ accuracy at 75m"
        ),
        TrainingRoutine(
            id = "gyro_micro",
            title = "Gyro Micro-Tracking Drill",
            difficulty = "Intermediate",
            durationMinutes = 6,
            weaponFocus = "UMP45 / M416 • Always On",
            summary = "Train steady wrist rotation with zero thumb drag to keep crosshairs glued on strafing enemies.",
            steps = listOf(
                "Aim at a fast-moving target at 25m WITHOUT touching right thumb to look.",
                "Track solely using subtle phone tilt for 60 continuous seconds.",
                "Practice jiggle-peeking while keeping dot locked on a fixed post.",
                "Check if dot overshoots: lower gyro by 15 points if shaky."
            ),
            targetMetric = "Zero overshoot wobble"
        ),
        TrainingRoutine(
            id = "cqc_hipfire",
            title = "CQC Hip-Fire & Jiggle Flow",
            difficulty = "Pro",
            durationMinutes = 7,
            weaponFocus = "Beryl M762 / AKM • No Scope",
            summary = "Sharpen head-level crosshair placement and unpredictable movement inside buildings.",
            steps = listOf(
                "Keep crosshair anchored at dummy head height while side-stepping.",
                "Strafe 0.5s left / 0.5s right continuously while spraying 20 rounds.",
                "Mix in crouch-drop shots only after landing your first 4 bullets.",
                "Transition cleanly from hip-fire into quick ADS on 15m targets."
            ),
            targetMetric = "30%+ headshot ratio in CQC"
        )
    )

    val gyroGuides = listOf(
        GyroGuideCard(
            id = "grip_posture",
            title = "Two-Hand Brace & Wrist Axis",
            tag = "FORM",
            description = "Rest your elbows lightly against your torso or desk. Rotate primarily from the wrists rather than swinging both arms.",
            drillTip = "Sit upright for 5 minutes and test full 180° left-right snaps comfortably."
        ),
        GyroGuideCard(
            id = "scope_vs_always",
            title = "Scope On vs Always On",
            tag = "MODE",
            description = "Use Scope On if you're transitioning from thumb play. Graduate to Always On once you want effortless CQC hip-fire tracking.",
            drillTip = "Play 3 TDM matches after switching before judging your consistency."
        ),
        GyroGuideCard(
            id = "overshoot_rule",
            title = "The 15-Point Fine-Tune Rule",
            tag = "TUNING",
            description = "If your reticle shakes past the target when shooting, drop that scope's gyro by 15. If pulling down feels exhausting, raise it by 15.",
            drillTip = "Adjust only ONE scope per training session to keep muscle memory intact."
        ),
        GyroGuideCard(
            id = "ads_gyro_split",
            title = "ADS Gyro vs Base Gyro",
            tag = "PRO",
            description = "Set Base Gyro slightly higher for fast target acquisition while keeping ADS Gyro 5–15% calmer for rock-solid sprays.",
            drillTip = "Ideal for 4x/6x mid-range beams where micro-stability beats raw speed."
        ),
        GyroGuideCard(
            id = "flat_calibration",
            title = "Hardware Drift Check",
            tag = "SENSOR",
            description = "If your view slowly drifts sideways without moving the phone, place it flat on a level surface for 5 seconds and restart.",
            drillTip = "Check the read-only Gyroscope Sensor badge at the top of this screen."
        ),
        GyroGuideCard(
            id = "car_tracking",
            title = "Vehicle Lead & Smooth Pan",
            tag = "DRILL",
            description = "Track fast cars by combining 70% forearm tilt with 30% steady thumb reset so you never run out of wrist angle.",
            drillTip = "Practice on the 100m speed track in Training Grounds with a 3x scope."
        )
    )

    val optimizationChecklist = listOf(
        OptimizationCheckItem("bg_apps", "Clear Background Apps", "Free RAM before launching to prevent micro-stutters in final zones.", "HIGH"),
        OptimizationCheckItem("refresh_lock", "Lock High Refresh Rate", "Confirm display is set to 90Hz/120Hz inside Android Display settings.", "HIGH"),
        OptimizationCheckItem("dnd_mode", "Enable Do Not Disturb", "Silence notifications and incoming banners that drop touch focus.", "MED"),
        OptimizationCheckItem("brightness_lock", "Disable Auto-Brightness", "Keep manual 70–80% brightness to stop thermal dimming mid-fight.", "HIGH"),
        OptimizationCheckItem("case_cooling", "Remove Heavy Case / Ventilate", "Lower skin temperature reduces CPU/GPU clock throttling.", "MED"),
        OptimizationCheckItem("graphics_smooth", "Graphics: Smooth + Max FPS", "Prioritize frame rate over shadows for clearer spotting & reaction time.", "HIGH"),
        OptimizationCheckItem("battery_charge", "Avoid Fast Charging In-Match", "Charging heat degrades sustained FPS and increases touch drift.", "MED"),
        OptimizationCheckItem("audio_eq", "Verify Stereo Audio Orientation", "Double-check headset L/R fit for accurate footstep direction cues.", "LOW")
    )

    fun starterPresets(): List<SensitivityPresetEntity> {
        val balanced = SettingsCalculator.recommend(DeviceTier.HIGH_END, Playstyle.FOUR_FINGER_CLAW, GyroMode.ALWAYS_ON)
        val thumbStable = SettingsCalculator.recommend(DeviceTier.MID_RANGE, Playstyle.THUMB, GyroMode.SCOPE_ON)
        val flagshipPro = SettingsCalculator.recommend(DeviceTier.FLAGSHIP, Playstyle.FIVE_FINGER_PRO, GyroMode.ALWAYS_ON)
        val nonGyro = SettingsCalculator.recommend(DeviceTier.MID_RANGE, Playstyle.FOUR_FINGER_CLAW, GyroMode.OFF)

        return listOf(
            SensitivityPresetEntity(
                id = 1001L,
                name = "Pro Balanced 90Hz",
                description = "Tight 3x/4x sprays with responsive Always-On gyro.",
                playstyle = Playstyle.FOUR_FINGER_CLAW.name,
                deviceTier = DeviceTier.HIGH_END.name,
                gyroMode = GyroMode.ALWAYS_ON.name,
                isBuiltIn = true,
                camTppNoScope = balanced.camera.tppNoScope,
                camFppNoScope = balanced.camera.fppNoScope,
                camRedDot = balanced.camera.redDot,
                cam2x = balanced.camera.scope2x,
                cam3x = balanced.camera.scope3x,
                cam4x = balanced.camera.scope4x,
                cam6x = balanced.camera.scope6x,
                cam8x = balanced.camera.scope8x,
                adsTppNoScope = balanced.ads.tppNoScope,
                adsFppNoScope = balanced.ads.fppNoScope,
                adsRedDot = balanced.ads.redDot,
                ads2x = balanced.ads.scope2x,
                ads3x = balanced.ads.scope3x,
                ads4x = balanced.ads.scope4x,
                ads6x = balanced.ads.scope6x,
                ads8x = balanced.ads.scope8x,
                freeLookTpp = balanced.freeLook.tppCamera,
                freeLookParachute = balanced.freeLook.parachuting,
                freeLookFpp = balanced.freeLook.fppCamera,
                gyroTppNoScope = balanced.gyro.tppNoScope,
                gyroFppNoScope = balanced.gyro.fppNoScope,
                gyroRedDot = balanced.gyro.redDot,
                gyro2x = balanced.gyro.scope2x,
                gyro3x = balanced.gyro.scope3x,
                gyro4x = balanced.gyro.scope4x,
                gyro6x = balanced.gyro.scope6x,
                gyro8x = balanced.gyro.scope8x,
                adsGyroTppNoScope = balanced.adsGyro.tppNoScope,
                adsGyroFppNoScope = balanced.adsGyro.fppNoScope,
                adsGyroRedDot = balanced.adsGyro.redDot,
                adsGyro2x = balanced.adsGyro.scope2x,
                adsGyro3x = balanced.adsGyro.scope3x,
                adsGyro4x = balanced.adsGyro.scope4x,
                adsGyro6x = balanced.adsGyro.scope6x,
                adsGyro8x = balanced.adsGyro.scope8x
            ),
            SensitivityPresetEntity(
                id = 1002L,
                name = "Thumb Comfort 60Hz",
                description = "Steady Scope-On gyro tuned for smooth two-thumb play.",
                playstyle = Playstyle.THUMB.name,
                deviceTier = DeviceTier.MID_RANGE.name,
                gyroMode = GyroMode.SCOPE_ON.name,
                isBuiltIn = true,
                camTppNoScope = thumbStable.camera.tppNoScope,
                camFppNoScope = thumbStable.camera.fppNoScope,
                camRedDot = thumbStable.camera.redDot,
                cam2x = thumbStable.camera.scope2x,
                cam3x = thumbStable.camera.scope3x,
                cam4x = thumbStable.camera.scope4x,
                cam6x = thumbStable.camera.scope6x,
                cam8x = thumbStable.camera.scope8x,
                adsTppNoScope = thumbStable.ads.tppNoScope,
                adsFppNoScope = thumbStable.ads.fppNoScope,
                adsRedDot = thumbStable.ads.redDot,
                ads2x = thumbStable.ads.scope2x,
                ads3x = thumbStable.ads.scope3x,
                ads4x = thumbStable.ads.scope4x,
                ads6x = thumbStable.ads.scope6x,
                ads8x = thumbStable.ads.scope8x,
                freeLookTpp = thumbStable.freeLook.tppCamera,
                freeLookParachute = thumbStable.freeLook.parachuting,
                freeLookFpp = thumbStable.freeLook.fppCamera,
                gyroTppNoScope = thumbStable.gyro.tppNoScope,
                gyroFppNoScope = thumbStable.gyro.fppNoScope,
                gyroRedDot = thumbStable.gyro.redDot,
                gyro2x = thumbStable.gyro.scope2x,
                gyro3x = thumbStable.gyro.scope3x,
                gyro4x = thumbStable.gyro.scope4x,
                gyro6x = thumbStable.gyro.scope6x,
                gyro8x = thumbStable.gyro.scope8x,
                adsGyroTppNoScope = thumbStable.adsGyro.tppNoScope,
                adsGyroFppNoScope = thumbStable.adsGyro.fppNoScope,
                adsGyroRedDot = thumbStable.adsGyro.redDot,
                adsGyro2x = thumbStable.adsGyro.scope2x,
                adsGyro3x = thumbStable.adsGyro.scope3x,
                adsGyro4x = thumbStable.adsGyro.scope4x,
                adsGyro6x = thumbStable.adsGyro.scope6x,
                adsGyro8x = thumbStable.adsGyro.scope8x
            ),
            SensitivityPresetEntity(
                id = 1003L,
                name = "Esports Rush 120Hz",
                description = "High-tempo 5-finger snap profile for flagship 120Hz panels.",
                playstyle = Playstyle.FIVE_FINGER_PRO.name,
                deviceTier = DeviceTier.FLAGSHIP.name,
                gyroMode = GyroMode.ALWAYS_ON.name,
                isBuiltIn = true,
                camTppNoScope = flagshipPro.camera.tppNoScope,
                camFppNoScope = flagshipPro.camera.fppNoScope,
                camRedDot = flagshipPro.camera.redDot,
                cam2x = flagshipPro.camera.scope2x,
                cam3x = flagshipPro.camera.scope3x,
                cam4x = flagshipPro.camera.scope4x,
                cam6x = flagshipPro.camera.scope6x,
                cam8x = flagshipPro.camera.scope8x,
                adsTppNoScope = flagshipPro.ads.tppNoScope,
                adsFppNoScope = flagshipPro.ads.fppNoScope,
                adsRedDot = flagshipPro.ads.redDot,
                ads2x = flagshipPro.ads.scope2x,
                ads3x = flagshipPro.ads.scope3x,
                ads4x = flagshipPro.ads.scope4x,
                ads6x = flagshipPro.ads.scope6x,
                ads8x = flagshipPro.ads.scope8x,
                freeLookTpp = flagshipPro.freeLook.tppCamera,
                freeLookParachute = flagshipPro.freeLook.parachuting,
                freeLookFpp = flagshipPro.freeLook.fppCamera,
                gyroTppNoScope = flagshipPro.gyro.tppNoScope,
                gyroFppNoScope = flagshipPro.gyro.fppNoScope,
                gyroRedDot = flagshipPro.gyro.redDot,
                gyro2x = flagshipPro.gyro.scope2x,
                gyro3x = flagshipPro.gyro.scope3x,
                gyro4x = flagshipPro.gyro.scope4x,
                gyro6x = flagshipPro.gyro.scope6x,
                gyro8x = flagshipPro.gyro.scope8x,
                adsGyroTppNoScope = flagshipPro.adsGyro.tppNoScope,
                adsGyroFppNoScope = flagshipPro.adsGyro.fppNoScope,
                adsGyroRedDot = flagshipPro.adsGyro.redDot,
                adsGyro2x = flagshipPro.adsGyro.scope2x,
                adsGyro3x = flagshipPro.adsGyro.scope3x,
                adsGyro4x = flagshipPro.adsGyro.scope4x,
                adsGyro6x = flagshipPro.adsGyro.scope6x,
                adsGyro8x = flagshipPro.adsGyro.scope8x
            ),
            SensitivityPresetEntity(
                id = 1004L,
                name = "Classic Touch (No Gyro)",
                description = "Touch-centric ADS sensitivity for players who keep gyro off.",
                playstyle = Playstyle.FOUR_FINGER_CLAW.name,
                deviceTier = DeviceTier.MID_RANGE.name,
                gyroMode = GyroMode.OFF.name,
                isBuiltIn = true,
                camTppNoScope = nonGyro.camera.tppNoScope,
                camFppNoScope = nonGyro.camera.fppNoScope,
                camRedDot = nonGyro.camera.redDot,
                cam2x = nonGyro.camera.scope2x,
                cam3x = nonGyro.camera.scope3x,
                cam4x = nonGyro.camera.scope4x,
                cam6x = nonGyro.camera.scope6x,
                cam8x = nonGyro.camera.scope8x,
                adsTppNoScope = nonGyro.ads.tppNoScope,
                adsFppNoScope = nonGyro.ads.fppNoScope,
                adsRedDot = nonGyro.ads.redDot,
                ads2x = nonGyro.ads.scope2x,
                ads3x = nonGyro.ads.scope3x,
                ads4x = nonGyro.ads.scope4x,
                ads6x = nonGyro.ads.scope6x,
                ads8x = nonGyro.ads.scope8x,
                freeLookTpp = nonGyro.freeLook.tppCamera,
                freeLookParachute = nonGyro.freeLook.parachuting,
                freeLookFpp = nonGyro.freeLook.fppCamera,
                gyroTppNoScope = nonGyro.gyro.tppNoScope,
                gyroFppNoScope = nonGyro.gyro.fppNoScope,
                gyroRedDot = nonGyro.gyro.redDot,
                gyro2x = nonGyro.gyro.scope2x,
                gyro3x = nonGyro.gyro.scope3x,
                gyro4x = nonGyro.gyro.scope4x,
                gyro6x = nonGyro.gyro.scope6x,
                gyro8x = nonGyro.gyro.scope8x,
                adsGyroTppNoScope = nonGyro.adsGyro.tppNoScope,
                adsGyroFppNoScope = nonGyro.adsGyro.fppNoScope,
                adsGyroRedDot = nonGyro.adsGyro.redDot,
                adsGyro2x = nonGyro.adsGyro.scope2x,
                adsGyro3x = nonGyro.adsGyro.scope3x,
                adsGyro4x = nonGyro.adsGyro.scope4x,
                adsGyro6x = nonGyro.adsGyro.scope6x,
                adsGyro8x = nonGyro.adsGyro.scope8x
            )
        )
    }
}
