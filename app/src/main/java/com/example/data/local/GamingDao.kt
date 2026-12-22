package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GamingDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM sensitivity_presets ORDER BY isBuiltIn ASC, createdAtMillis DESC")
    fun observePresets(): Flow<List<SensitivityPresetEntity>>

    @Query("SELECT COUNT(*) FROM sensitivity_presets")
    suspend fun countPresets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: SensitivityPresetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresets(presets: List<SensitivityPresetEntity>)

    @Query("DELETE FROM sensitivity_presets WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomPresetById(id: Long)

    @Query("DELETE FROM sensitivity_presets WHERE isBuiltIn = 0")
    suspend fun deleteAllCustomPresets()

    @Query("SELECT * FROM training_progress")
    fun observeTrainingProgress(): Flow<List<TrainingProgressEntity>>

    @Query("SELECT * FROM training_progress WHERE routineId = :routineId")
    suspend fun getTrainingProgressOnce(routineId: String): TrainingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrainingProgress(progress: TrainingProgressEntity)

    @Query("DELETE FROM training_progress")
    suspend fun clearTrainingProgress()

    @Query("SELECT * FROM checklist_state")
    fun observeChecklist(): Flow<List<ChecklistStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistItem(item: ChecklistStateEntity)

    @Query("DELETE FROM checklist_state")
    suspend fun clearChecklist()
}
