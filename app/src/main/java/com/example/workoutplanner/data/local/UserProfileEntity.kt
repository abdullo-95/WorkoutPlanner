package com.example.workoutplanner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.workoutplanner.domain.model.WorkoutGoal

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val userId: String = "guest",
    val nickname: String = "Спортсмен",
    val weightKg: Double = 70.0,
    val heightCm: Double = 175.0,
    val age: Int = 22,
    val goal: String = WorkoutGoal.MAINTENANCE.title
)
