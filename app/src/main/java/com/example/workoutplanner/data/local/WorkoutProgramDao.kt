package com.example.workoutplanner.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutProgramDao {

    @Query("SELECT * FROM workout_programs WHERE userId = :userId ORDER BY createdAt DESC")
    fun observePrograms(userId: String): Flow<List<WorkoutProgramEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgram(program: WorkoutProgramEntity)

    @Delete
    suspend fun deleteProgram(program: WorkoutProgramEntity)
}
