package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceHardwareReader
import com.example.data.GamingRepository
import com.example.data.local.AppDatabase
import com.example.data.local.SensitivityPresetEntity
import com.example.data.local.TrainingProgressEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppDestination
import com.example.data.model.CatalogData
import com.example.data.model.DeviceHardwareSnapshot
import com.example.data.model.DeviceSpec
import com.example.data.model.GyroMode
import com.example.data.model.Playstyle
import com.example.data.model.RecommendedConfig
import com.example.data.model.SettingsCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DataLoadState {
    data object Loading : DataLoadState
    data object Ready : DataLoadState
    data class Error(val message: String) : DataLoadState
}

data class ActiveDrillTimer(
    val routineId: String,
    val remainingSeconds: Int,
    val totalSeconds: Int,
    val isRunning: Boolean
)

data class MainUiState(
    val loadState: DataLoadState = DataLoadState.Loading,
    val currentDestination: AppDestination = AppDestination.HOME,
    val profile: UserProfileEntity = UserProfileEntity(),
    val presets: List<SensitivityPresetEntity> = emptyList(),
    val trainingProgress: Map<String, TrainingProgressEntity> = emptyMap(),
    val checklistStates: Map<String, Boolean> = emptyMap(),
    val hardware: DeviceHardwareSnapshot = DeviceHardwareSnapshot(
        manufacturer = "Android",
        model = "Device",
        androidVersion = "",
        activeRefreshRateHz = 60,
        supportedRefreshRates = listOf(60),
        hasGyroscopeSensor = true
    ),
    val activeDrillTimer: ActiveDrillTimer? = null
) {
    val selectedDevice: DeviceSpec
        get() = CatalogData.devices.firstOrNull { it.id == profile.selectedDeviceId }
            ?: CatalogData.devices.first()

    val currentPlaystyle: Playstyle
        get() = Playstyle.entries.firstOrNull { it.name == profile.playstyle }
            ?: Playstyle.FOUR_FINGER_CLAW

    val currentGyroMode: GyroMode
        get() = GyroMode.entries.firstOrNull { it.name == profile.gyroMode }
            ?: GyroMode.ALWAYS_ON

    val recommended: RecommendedConfig
        get() = SettingsCalculator.recommend(
            tier = selectedDevice.tier,
            playstyle = currentPlaystyle,
            gyroMode = currentGyroMode
        )

    val todayKey: String
        get() = GamingRepository.todayKey()

    val completedTodayCount: Int
        get() = trainingProgress.values.count { it.lastCompletedDate == todayKey }

    val totalCompletedDrills: Int
        get() = trainingProgress.values.sumOf { it.completedCount }

    val totalMinutesTrained: Int
        get() = trainingProgress.values.sumOf { it.totalMinutesLogged }

    val checklistCheckedCount: Int
        get() = CatalogData.optimizationChecklist.count { checklistStates[it.id] == true }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamingRepository(AppDatabase.getInstance(application).gamingDao())

    private val _uiState = MutableStateFlow(
        MainUiState(hardware = DeviceHardwareReader.readSnapshot(application))
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(loadState = DataLoadState.Error(err.localizedMessage ?: "Failed to initialize local storage."))
                    }
                    return@launch
                }

            combine(
                repository.profileFlow,
                repository.presetsFlow,
                repository.trainingProgressFlow,
                repository.checklistFlow
            ) { profile, presets, progressList, checklistList ->
                Quad(profile, presets, progressList, checklistList)
            }
                .catch { err ->
                    _uiState.update {
                        it.copy(loadState = DataLoadState.Error(err.localizedMessage ?: "Database read error."))
                    }
                }
                .collect { (profile, presets, progressList, checklistList) ->
                    _uiState.update { state ->
                        state.copy(
                            loadState = DataLoadState.Ready,
                            profile = profile ?: UserProfileEntity(),
                            presets = presets,
                            trainingProgress = progressList.associateBy { it.routineId },
                            checklistStates = checklistList.associate { it.itemId to it.isChecked }
                        )
                    }
                }
        }
    }

    fun retryLoad() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadState = DataLoadState.Loading) }
            runCatching { repository.ensureSeeded() }
                .onSuccess { _uiState.update { it.copy(loadState = DataLoadState.Ready) } }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(loadState = DataLoadState.Error(err.localizedMessage ?: "Retry failed."))
                    }
                }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun updateProfile(transform: (UserProfileEntity) -> UserProfileEntity) {
        val current = _uiState.value.profile
        val next = transform(current)
        viewModelScope.launch {
            runCatching { repository.updateProfile(next) }
                .onFailure { _events.tryEmit("Could not save setting. Please retry.") }
        }
    }

    fun applyRecommendedAll() {
        val rec = _uiState.value.recommended
        val device = _uiState.value.selectedDevice
        updateProfile {
            it.copy(
                activePresetName = "Auto • ${device.modelName}",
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
                freeLookFpp = rec.freeLook.fppCamera
            )
        }
        _events.tryEmit("Applied recommended sensitivity for ${device.modelName}")
    }

    fun applyRecommendedGyro() {
        val rec = _uiState.value.recommended
        updateProfile {
            it.copy(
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
        }
        _events.tryEmit("Applied recommended gyroscope values")
    }

    fun applyPreset(preset: SensitivityPresetEntity) {
        updateProfile {
            it.copy(
                activePresetName = preset.name,
                playstyle = preset.playstyle,
                gyroMode = preset.gyroMode,
                camTppNoScope = preset.camTppNoScope,
                camFppNoScope = preset.camFppNoScope,
                camRedDot = preset.camRedDot,
                cam2x = preset.cam2x,
                cam3x = preset.cam3x,
                cam4x = preset.cam4x,
                cam6x = preset.cam6x,
                cam8x = preset.cam8x,
                adsTppNoScope = preset.adsTppNoScope,
                adsFppNoScope = preset.adsFppNoScope,
                adsRedDot = preset.adsRedDot,
                ads2x = preset.ads2x,
                ads3x = preset.ads3x,
                ads4x = preset.ads4x,
                ads6x = preset.ads6x,
                ads8x = preset.ads8x,
                freeLookTpp = preset.freeLookTpp,
                freeLookParachute = preset.freeLookParachute,
                freeLookFpp = preset.freeLookFpp,
                gyroTppNoScope = preset.gyroTppNoScope,
                gyroFppNoScope = preset.gyroFppNoScope,
                gyroRedDot = preset.gyroRedDot,
                gyro2x = preset.gyro2x,
                gyro3x = preset.gyro3x,
                gyro4x = preset.gyro4x,
                gyro6x = preset.gyro6x,
                gyro8x = preset.gyro8x,
                adsGyroTppNoScope = preset.adsGyroTppNoScope,
                adsGyroFppNoScope = preset.adsGyroFppNoScope,
                adsGyroRedDot = preset.adsGyroRedDot,
                adsGyro2x = preset.adsGyro2x,
                adsGyro3x = preset.adsGyro3x,
                adsGyro4x = preset.adsGyro4x,
                adsGyro6x = preset.adsGyro6x,
                adsGyro8x = preset.adsGyro8x
            )
        }
        _events.tryEmit("Loaded preset \"${preset.name}\"")
    }

    fun saveCustomPreset(name: String, description: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit("Enter a preset name before saving.")
            return
        }
        val state = _uiState.value
        viewModelScope.launch {
            runCatching {
                repository.saveCustomPreset(
                    name = trimmed,
                    description = description,
                    profile = state.profile,
                    deviceTier = state.selectedDevice.tier
                )
                repository.updateProfile(state.profile.copy(activePresetName = trimmed))
            }
                .onSuccess { _events.tryEmit("Saved custom preset \"$trimmed\"") }
                .onFailure { _events.tryEmit("Failed to save preset locally.") }
        }
    }

    fun deletePreset(preset: SensitivityPresetEntity) {
        if (preset.isBuiltIn) return
        viewModelScope.launch {
            runCatching { repository.deleteCustomPreset(preset.id) }
                .onSuccess { _events.tryEmit("Deleted preset \"${preset.name}\"") }
                .onFailure { _events.tryEmit("Unable to delete preset.") }
        }
    }

    fun copyCurrentConfigToClipboard(context: Context) {
        val state = _uiState.value
        val formatted = repository.formatSettingsExport(state.profile, state.selectedDevice)
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("PUBG Gaming Config", formatted))
        _events.tryEmit("Config copied to clipboard")
    }

    fun selectDevice(deviceId: String) {
        val device = CatalogData.devices.firstOrNull { it.id == deviceId } ?: return
        updateProfile { it.copy(selectedDeviceId = deviceId) }
        _events.tryEmit("Device profile set to ${device.brand} ${device.modelName}")
    }

    fun toggleChecklistItem(itemId: String, checked: Boolean) {
        viewModelScope.launch {
            runCatching { repository.setChecklistChecked(itemId, checked) }
                .onFailure { _events.tryEmit("Could not update checklist item.") }
        }
    }

    fun markRoutineCompleted(routineId: String, durationMinutes: Int) {
        viewModelScope.launch {
            runCatching { repository.completeTrainingRoutine(routineId, durationMinutes) }
                .onSuccess { _events.tryEmit("Routine logged! +$durationMinutes min") }
                .onFailure { _events.tryEmit("Could not save training progress.") }
        }
    }

    fun toggleDrillTimer(routineId: String, durationMinutes: Int) {
        val current = _uiState.value.activeDrillTimer
        if (current != null && current.routineId == routineId) {
            if (current.isRunning) {
                timerJob?.cancel()
                _uiState.update { it.copy(activeDrillTimer = current.copy(isRunning = false)) }
            } else {
                startTimerLoop(current.routineId, current.remainingSeconds, current.totalSeconds)
            }
        } else {
            val totalSeconds = durationMinutes * 60
            startTimerLoop(routineId, totalSeconds, totalSeconds)
        }
    }

    fun resetDrillTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(activeDrillTimer = null) }
    }

    private fun startTimerLoop(routineId: String, startSeconds: Int, totalSeconds: Int) {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                activeDrillTimer = ActiveDrillTimer(
                    routineId = routineId,
                    remainingSeconds = startSeconds,
                    totalSeconds = totalSeconds,
                    isRunning = true
                )
            )
        }
        timerJob = viewModelScope.launch {
            var remaining = startSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.update {
                    it.copy(activeDrillTimer = it.activeDrillTimer?.copy(remainingSeconds = remaining))
                }
            }
            _uiState.update { it.copy(activeDrillTimer = null) }
            val routine = CatalogData.trainingRoutines.firstOrNull { it.id == routineId }
            if (routine != null) {
                markRoutineCompleted(routine.id, routine.durationMinutes)
            }
        }
    }

    fun refreshHardwareInfo() {
        val snapshot = DeviceHardwareReader.readSnapshot(getApplication())
        _uiState.update { it.copy(hardware = snapshot) }
        _events.tryEmit("Hardware scan refreshed (${snapshot.activeRefreshRateHz} Hz)")
    }

    fun resetSettings(resetCustomPresets: Boolean, resetTraining: Boolean) {
        timerJob?.cancel()
        viewModelScope.launch {
            runCatching {
                repository.resetAllSettings(resetCustomPresets, resetTraining)
                _uiState.update { it.copy(activeDrillTimer = null) }
            }
                .onSuccess { _events.tryEmit("Settings restored to defaults") }
                .onFailure { _events.tryEmit("Reset failed. Please try again.") }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
