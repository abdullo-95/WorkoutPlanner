package com.example.workoutplanner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "workout_programs")
data class WorkoutProgramEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "guest",
    val name: String,
    val exerciseIdsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)
