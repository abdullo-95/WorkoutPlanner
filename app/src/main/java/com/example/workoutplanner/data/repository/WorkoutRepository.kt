package com.example.workoutplanner.data.repository

import com.example.workoutplanner.data.local.UserProfileDao
import com.example.workoutplanner.data.local.UserProfileEntity
import com.example.workoutplanner.data.local.WorkoutDao
import com.example.workoutplanner.data.local.WorkoutEntity
import com.example.workoutplanner.data.local.WorkoutProgramDao
import com.example.workoutplanner.data.local.WorkoutProgramEntity
import com.example.workoutplanner.data.remote.FirestoreSyncService
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val profileDao: UserProfileDao,
    private val programDao: WorkoutProgramDao,
    private val remoteSync: FirestoreSyncService = FirestoreSyncService()
) {

    fun observeWorkouts(userId: String): Flow<List<WorkoutEntity>> =
        workoutDao.observeWorkouts(userId)

    fun observeWorkoutById(workoutId: String): Flow<WorkoutEntity?> =
        workoutDao.observeWorkoutById(workoutId)

    fun observeProfile(userId: String): Flow<UserProfileEntity?> =
        profileDao.observeProfile(userId)

    fun observePrograms(userId: String): Flow<List<WorkoutProgramEntity>> =
        programDao.observePrograms(userId)

    suspend fun saveProgram(program: WorkoutProgramEntity) {
        programDao.insertProgram(program)
    }

    suspend fun deleteProgram(program: WorkoutProgramEntity) {
        programDao.deleteProgram(program)
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        profileDao.upsertProfile(profile)
        remoteSync.uploadProfile(profile)
    }

    suspend fun saveWorkout(workout: WorkoutEntity) {
        workoutDao.insertWorkout(workout.copy(isSynced = false))
        val result = remoteSync.uploadWorkout(workout)
        if (result.isSuccess && workout.userId != "guest") {
            workoutDao.insertWorkout(workout.copy(isSynced = true))
        }
    }

    suspend fun updateWorkout(workout: WorkoutEntity) {
        workoutDao.updateWorkout(workout.copy(isSynced = false))
        val result = remoteSync.uploadWorkout(workout)
        if (result.isSuccess && workout.userId != "guest") {
            workoutDao.updateWorkout(workout.copy(isSynced = true))
        }
    }

    suspend fun deleteWorkout(workout: WorkoutEntity) {
        workoutDao.deleteWorkout(workout)
        remoteSync.deleteWorkout(workout.userId, workout.id)
    }

    suspend fun syncWithCloud(userId: String) {
        if (userId == "guest") return
        remoteSync.fetchProfile(userId).onSuccess { remoteProfile ->
            if (remoteProfile != null) {
                profileDao.upsertProfile(remoteProfile)
            }
        }
        val unsynced = workoutDao.getUnsyncedWorkouts(userId)
        for (item in unsynced) {
            if (remoteSync.uploadWorkout(item).isSuccess) {
                workoutDao.insertWorkout(item.copy(isSynced = true))
            }
        }
        remoteSync.fetchWorkouts(userId).onSuccess { remoteList ->
            remoteList.forEach { workoutDao.insertWorkout(it) }
        }
    }

    suspend fun getAllWorkoutsForExport(userId: String): List<WorkoutEntity> =
        workoutDao.getAllWorkoutsSync(userId)
}
