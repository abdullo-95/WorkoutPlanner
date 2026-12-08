package com.example.workoutplanner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "guest",
    val goal: String,
    val activityType: String,
    val durationMinutes: Int,
    val durationSeconds: Int = durationMinutes * 60,
    val weightKg: Double,
    val exercisesCount: Int = 1,
    val sets: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val bodyweightStats: String = "",
    val caloriesBurned: Double,
    val intensity: String,
    val recommendation: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
