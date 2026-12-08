package com.example.workoutplanner.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeWorkouts(userId: String): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE id = :workoutId LIMIT 1")
    fun observeWorkoutById(workoutId: String): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllWorkoutsSync(userId: String): List<WorkoutEntity>

    @Query("SELECT * FROM workouts WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsyncedWorkouts(userId: String): List<WorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity)

    @Update
    suspend fun updateWorkout(workout: WorkoutEntity)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)
}
