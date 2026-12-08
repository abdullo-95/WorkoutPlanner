package com.example.workoutplanner.data.remote

import com.example.workoutplanner.data.local.UserProfileEntity
import com.example.workoutplanner.data.local.WorkoutEntity
import com.example.workoutplanner.domain.model.WorkoutGoal
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreSyncService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun isNicknameAvailable(nickname: String): Result<Boolean> = runCatching {
        val key = nickname.trim().lowercase()
        val doc = firestore.collection("nicknames").document(key).get().await()
        !doc.exists()
    }

    suspend fun reserveNickname(nickname: String, userId: String): Result<Unit> = runCatching {
        val key = nickname.trim().lowercase()
        firestore.collection("nicknames").document(key)
            .set(mapOf("nickname" to nickname.trim(), "userId" to userId))
            .await()
    }

    suspend fun uploadWorkout(workout: WorkoutEntity): Result<Unit> = runCatching {
        if (workout.userId == "guest") return@runCatching
        val data = hashMapOf(
            "id" to workout.id,
            "userId" to workout.userId,
            "goal" to workout.goal,
            "activityType" to workout.activityType,
            "durationMinutes" to workout.durationMinutes,
            "durationSeconds" to workout.durationSeconds,
            "weightKg" to workout.weightKg,
            "exercisesCount" to workout.exercisesCount,
            "sets" to workout.sets,
            "totalVolumeKg" to workout.totalVolumeKg,
            "bodyweightStats" to workout.bodyweightStats,
            "caloriesBurned" to workout.caloriesBurned,
            "intensity" to workout.intensity,
            "recommendation" to workout.recommendation,
            "notes" to workout.notes,
            "timestamp" to workout.timestamp
        )
        firestore.collection("users")
            .document(workout.userId)
            .collection("workouts")
            .document(workout.id)
            .set(data)
            .await()
    }

    suspend fun deleteWorkout(userId: String, workoutId: String): Result<Unit> = runCatching {
        if (userId == "guest") return@runCatching
        firestore.collection("users")
            .document(userId)
            .collection("workouts")
            .document(workoutId)
            .delete()
            .await()
    }

    suspend fun fetchWorkouts(userId: String): Result<List<WorkoutEntity>> = runCatching {
        if (userId == "guest") return@runCatching emptyList()
        val snapshot = firestore.collection("users")
            .document(userId)
            .collection("workouts")
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            val mins = (doc.getLong("durationMinutes") ?: 0L).toInt()
            WorkoutEntity(
                id = doc.getString("id") ?: doc.id,
                userId = userId,
                goal = doc.getString("goal") ?: "",
                activityType = doc.getString("activityType") ?: "",
                durationMinutes = mins,
                durationSeconds = (doc.getLong("durationSeconds") ?: (mins * 60L)).toInt(),
                weightKg = doc.getDouble("weightKg") ?: 70.0,
                exercisesCount = (doc.getLong("exercisesCount") ?: 1L).toInt(),
                sets = (doc.getLong("sets") ?: 0L).toInt(),
                totalVolumeKg = doc.getDouble("totalVolumeKg") ?: 0.0,
                bodyweightStats = doc.getString("bodyweightStats") ?: "",
                caloriesBurned = doc.getDouble("caloriesBurned") ?: 0.0,
                intensity = doc.getString("intensity") ?: "",
                recommendation = doc.getString("recommendation") ?: "",
                notes = doc.getString("notes") ?: "",
                timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                isSynced = true
            )
        }
    }

    suspend fun uploadProfile(profile: UserProfileEntity): Result<Unit> = runCatching {
        if (profile.userId == "guest") return@runCatching
        val data = hashMapOf(
            "nickname" to profile.nickname,
            "weightKg" to profile.weightKg,
            "heightCm" to profile.heightCm,
            "age" to profile.age,
            "goal" to profile.goal
        )
        firestore.collection("users")
            .document(profile.userId)
            .set(data)
            .await()
    }

    suspend fun fetchProfile(userId: String): Result<UserProfileEntity?> = runCatching {
        if (userId == "guest") return@runCatching null
        val doc = firestore.collection("users").document(userId).get().await()
        if (!doc.exists()) return@runCatching null
        UserProfileEntity(
            userId = userId,
            nickname = doc.getString("nickname") ?: "Спортсмен",
            weightKg = doc.getDouble("weightKg") ?: 70.0,
            heightCm = doc.getDouble("heightCm") ?: 175.0,
            age = (doc.getLong("age") ?: 22L).toInt(),
            goal = doc.getString("goal") ?: WorkoutGoal.MAINTENANCE.title
        )
    }
}
