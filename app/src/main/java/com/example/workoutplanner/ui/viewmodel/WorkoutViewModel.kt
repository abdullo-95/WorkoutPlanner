package com.example.workoutplanner.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutplanner.data.local.AppDatabase
import com.example.workoutplanner.data.local.UserProfileEntity
import com.example.workoutplanner.data.local.WorkoutEntity
import com.example.workoutplanner.data.local.WorkoutProgramEntity
import com.example.workoutplanner.data.repository.WorkoutRepository
import com.example.workoutplanner.domain.logic.CalorieCalculator
import com.example.workoutplanner.domain.logic.InputValidator
import com.example.workoutplanner.domain.model.ActiveExerciseUi
import com.example.workoutplanner.domain.model.ActiveSetUi
import com.example.workoutplanner.domain.model.CalculationResult
import com.example.workoutplanner.domain.model.ExerciseCatalog
import com.example.workoutplanner.domain.model.ExerciseDefinition
import com.example.workoutplanner.domain.model.WorkoutGoal
import com.example.workoutplanner.notifications.WorkoutReminderWorker
import com.example.workoutplanner.ui.theme.ThemePalette
import com.example.workoutplanner.utils.ExportManager
import com.example.workoutplanner.utils.SettingsPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

enum class SortOption(val title: String) {
    DATE_DESC("Сначала новые"),
    DATE_ASC("Сначала старые"),
    CALORIES_DESC("Больше калорий"),
    VOLUME_DESC("Больше тоннаж")
}

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = WorkoutRepository(
        db.workoutDao(),
        db.userProfileDao(),
        db.workoutProgramDao()
    )
    private val prefs = SettingsPreferences(application)

    private val _currentUserId = MutableStateFlow("guest")

    private val _isDarkTheme = MutableStateFlow(prefs.isDarkTheme)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _themePalette = MutableStateFlow(prefs.themePalette)
    val themePalette: StateFlow<ThemePalette> = _themePalette.asStateFlow()

    private val _waterMlToday = MutableStateFlow(prefs.waterMlToday)
    val waterMlToday: StateFlow<Int> = _waterMlToday.asStateFlow()

    private val _remindersEnabled = MutableStateFlow(prefs.remindersEnabled)
    val remindersEnabled: StateFlow<Boolean> = _remindersEnabled.asStateFlow()

    private val _reminderIntervalHours = MutableStateFlow(prefs.reminderIntervalHours)
    val reminderIntervalHours: StateFlow<Long> = _reminderIntervalHours.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilterActivity = MutableStateFlow<String?>(null)
    val selectedFilterActivity: StateFlow<String?> = _selectedFilterActivity.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DATE_DESC)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _lastResult = MutableStateFlow<CalculationResult?>(null)
    val lastResult: StateFlow<CalculationResult?> = _lastResult.asStateFlow()

    // Живая тренировка и её глобальный таймер (сохраняется при сворачивании)
    private val _isSessionActive = MutableStateFlow(false)
    val isSessionActive: StateFlow<Boolean> = _isSessionActive.asStateFlow()

    private val _sessionSecondsElapsed = MutableStateFlow(0)
    val sessionSecondsElapsed: StateFlow<Int> = _sessionSecondsElapsed.asStateFlow()

    private val _sessionTitle = MutableStateFlow("Тренировка")
    val sessionTitle: StateFlow<String> = _sessionTitle.asStateFlow()

    private val _sessionGoal = MutableStateFlow(WorkoutGoal.FREE)
    val sessionGoal: StateFlow<WorkoutGoal> = _sessionGoal.asStateFlow()

    private val _activeExercises = MutableStateFlow<List<ActiveExerciseUi>>(emptyList())
    val activeExercises: StateFlow<List<ActiveExerciseUi>> = _activeExercises.asStateFlow()

    private var timerJob: Job? = null

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val userProfile: StateFlow<UserProfileEntity> = _currentUserId
        .flatMapLatest { uid -> repository.observeProfile(uid) }
        .combine(_currentUserId) { profile, uid ->
            profile ?: UserProfileEntity(userId = uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val programs: StateFlow<List<WorkoutProgramEntity>> = _currentUserId
        .flatMapLatest { uid -> repository.observePrograms(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredWorkouts: StateFlow<List<WorkoutEntity>> = _currentUserId
        .flatMapLatest { uid -> repository.observeWorkouts(uid) }
        .combine(_searchQuery) { list, query ->
            if (query.isBlank()) list
            else list.filter {
                it.activityType.contains(query, ignoreCase = true) ||
                    it.goal.contains(query, ignoreCase = true) ||
                    it.notes.contains(query, ignoreCase = true)
            }
        }
        .combine(_selectedFilterActivity) { list, activityFilter ->
            if (activityFilter == null) list
            else list.filter { it.activityType.contains(activityFilter, ignoreCase = true) }
        }
        .combine(_sortOption) { list, sort ->
            when (sort) {
                SortOption.DATE_DESC -> list.sortedByDescending { it.timestamp }
                SortOption.DATE_ASC -> list.sortedBy { it.timestamp }
                SortOption.CALORIES_DESC -> list.sortedByDescending { it.caloriesBurned }
                SortOption.VOLUME_DESC -> list.sortedByDescending { it.totalVolumeKg }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setUserId(userId: String) {
        if (_currentUserId.value != userId) {
            _currentUserId.value = userId
            viewModelScope.launch {
                repository.syncWithCloud(userId)
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun addWater(ml: Int) {
        val updated = (_waterMlToday.value + ml).coerceIn(0, 8000)
        prefs.waterMlToday = updated
        _waterMlToday.value = updated
    }

    fun resetWater() {
        prefs.waterMlToday = 0
        _waterMlToday.value = 0
    }

    fun adjustWeight(deltaKg: Double) {
        val current = userProfile.value
        val nextWeight = (((current.weightKg + deltaKg).coerceIn(25.0, 350.0)) * 10.0).roundToInt() / 10.0
        viewModelScope.launch {
            repository.saveProfile(current.copy(weightKg = nextWeight))
        }
    }

    private fun startSessionTimer() {
        timerJob?.cancel()
        _sessionSecondsElapsed.value = 0
        _isSessionActive.value = true
        timerJob = viewModelScope.launch {
            while (_isSessionActive.value) {
                delay(1000L)
                _sessionSecondsElapsed.value += 1
            }
        }
    }

    fun startSingleExerciseSession(exercise: ExerciseDefinition, goal: WorkoutGoal) {
        _sessionTitle.value = exercise.title
        _sessionGoal.value = goal
        _activeExercises.value = listOf(createDefaultActiveExercise(exercise))
        startSessionTimer()
    }

    fun startEmptySession() {
        val goal = WorkoutGoal.entries.find { it.title == userProfile.value.goal } ?: WorkoutGoal.FREE
        _sessionTitle.value = "Свободная тренировка"
        _sessionGoal.value = goal
        _activeExercises.value = emptyList()
        startSessionTimer()
    }

    fun startProgramSession(program: WorkoutProgramEntity) {
        val goal = WorkoutGoal.entries.find { it.title == userProfile.value.goal } ?: WorkoutGoal.FREE
        _sessionTitle.value = program.name
        _sessionGoal.value = goal
        val exercises = program.exerciseIdsCsv
            .split(",")
            .mapNotNull { ExerciseCatalog.findById(it.trim()) }
            .map { createDefaultActiveExercise(it) }
        _activeExercises.value = exercises
        startSessionTimer()
    }

    private fun createDefaultActiveExercise(exercise: ExerciseDefinition): ActiveExerciseUi {
        val defaultWeight = if (exercise.isBodyweightRepsOnly) "0" else "35"
        val defaultReps = if (exercise.isBodyweightRepsOnly) "20" else "10"
        return ActiveExerciseUi(
            uid = UUID.randomUUID().toString(),
            exercise = exercise,
            sets = listOf(
                ActiveSetUi(1, defaultWeight, defaultReps, false),
                ActiveSetUi(2, defaultWeight, defaultReps, false),
                ActiveSetUi(3, defaultWeight, defaultReps, false)
            )
        )
    }

    fun addExerciseToActiveSession(exercise: ExerciseDefinition) {
        _activeExercises.value = _activeExercises.value + createDefaultActiveExercise(exercise)
    }

    fun removeExerciseFromActiveSession(uid: String) {
        _activeExercises.value = _activeExercises.value.filterNot { it.uid == uid }
    }

    fun addSetToExercise(uid: String) {
        _activeExercises.value = _activeExercises.value.map { item ->
            if (item.uid != uid) item
            else {
                val last = item.sets.lastOrNull()
                val nextSet = ActiveSetUi(
                    setNumber = item.sets.size + 1,
                    weightText = last?.weightText ?: "35",
                    repsText = last?.repsText ?: "10",
                    isCompleted = false
                )
                item.copy(sets = item.sets + nextSet)
            }
        }
    }

    fun removeSetFromExercise(uid: String, setNumber: Int) {
        _activeExercises.value = _activeExercises.value.map { item ->
            if (item.uid != uid || item.sets.size <= 1) item
            else {
                val renumbered = item.sets
                    .filterNot { it.setNumber == setNumber }
                    .mapIndexed { index, s -> s.copy(setNumber = index + 1) }
                item.copy(sets = renumbered)
            }
        }
    }

    fun updateSet(uid: String, setNumber: Int, weightText: String? = null, repsText: String? = null, completed: Boolean? = null) {
        _activeExercises.value = _activeExercises.value.map { item ->
            if (item.uid != uid) item
            else {
                val updatedSets = item.sets.map { s ->
                    if (s.setNumber != setNumber) s
                    else s.copy(
                        weightText = weightText ?: s.weightText,
                        repsText = repsText ?: s.repsText,
                        isCompleted = completed ?: s.isCompleted
                    )
                }
                item.copy(sets = updatedSets)
            }
        }
    }

    fun finishActiveSession(): Boolean {
        val currentList = _activeExercises.value
        if (currentList.isEmpty()) {
            _message.value = "Добавьте хотя бы одно упражнение"
            return false
        }

        val durationSeconds = _sessionSecondsElapsed.value
        _isSessionActive.value = false
        timerJob?.cancel()

        val bodyWeight = userProfile.value.weightKg
        val result = CalorieCalculator.calculateSession(
            bodyWeightKg = bodyWeight,
            exercises = currentList,
            durationSeconds = durationSeconds,
            goal = _sessionGoal.value,
            sessionTitle = _sessionTitle.value
        )
        _lastResult.value = result

        val namesSummary = currentList.joinToString(", ") { it.exercise.title }
        val entity = WorkoutEntity(
            userId = _currentUserId.value,
            goal = _sessionGoal.value.title,
            activityType = if (currentList.size == 1) currentList.first().exercise.title else "${_sessionTitle.value} ($namesSummary)",
            durationMinutes = max(1, durationSeconds / 60),
            durationSeconds = durationSeconds,
            weightKg = bodyWeight,
            exercisesCount = currentList.size,
            sets = result.totalSets,
            totalVolumeKg = result.totalVolumeKg,
            bodyweightStats = result.bodyweightStats,
            caloriesBurned = result.caloriesBurned,
            intensity = result.intensity.title,
            recommendation = result.recommendation
        )
        viewModelScope.launch {
            repository.saveWorkout(entity)
        }
        return true
    }

    fun cancelActiveSession() {
        _isSessionActive.value = false
        timerJob?.cancel()
        _activeExercises.value = emptyList()
        _sessionSecondsElapsed.value = 0
    }

    fun createProgram(name: String, selectedIds: List<String>): Boolean {
        if (name.isBlank()) {
            _message.value = "Введите название программы"
            return false
        }
        if (selectedIds.isEmpty()) {
            _message.value = "Выберите хотя бы одно упражнение"
            return false
        }
        val program = WorkoutProgramEntity(
            userId = _currentUserId.value,
            name = name.trim(),
            exerciseIdsCsv = selectedIds.joinToString(",")
        )
        viewModelScope.launch {
            repository.saveProgram(program)
            _message.value = "Программа «${program.name}» сохранена"
        }
        return true
    }

    fun deleteProgram(program: WorkoutProgramEntity) {
        viewModelScope.launch {
            repository.deleteProgram(program)
        }
    }

    fun updateProfile(
        nickname: String,
        weightText: String,
        heightText: String,
        ageText: String,
        goal: WorkoutGoal
    ): Boolean {
        val nickCheck = InputValidator.validateNickname(nickname)
        if (!nickCheck.isValid) {
            _message.value = nickCheck.errorMessage
            return false
        }
        val validation = InputValidator.validateProfile(weightText, heightText, ageText)
        if (!validation.isValid) {
            _message.value = validation.errorMessage
            return false
        }
        val profile = UserProfileEntity(
            userId = _currentUserId.value,
            nickname = nickname.trim(),
            weightKg = weightText.replace(",", ".").toDouble(),
            heightCm = heightText.replace(",", ".").toDouble(),
            age = ageText.toInt(),
            goal = goal.title
        )
        viewModelScope.launch {
            repository.saveProfile(profile)
            _message.value = "Профиль сохранен"
        }
        return true
    }

    fun observeWorkout(workoutId: String): Flow<WorkoutEntity?> =
        repository.observeWorkoutById(workoutId)

    fun updateWorkoutDetails(workout: WorkoutEntity, newDurationMinText: String, newNotes: String): Boolean {
        val check = InputValidator.validateDuration(newDurationMinText)
        if (!check.isValid) {
            _message.value = check.errorMessage
            return false
        }
        val newDurationMin = newDurationMinText.toInt()
        val updated = workout.copy(
            durationMinutes = newDurationMin,
            durationSeconds = newDurationMin * 60,
            notes = newNotes.trim()
        )
        viewModelScope.launch {
            repository.updateWorkout(updated)
            _message.value = "Запись обновлена"
        }
        return true
    }

    fun deleteWorkout(workout: WorkoutEntity) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
            _message.value = "Тренировка удалена"
        }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setFilterActivity(activity: String?) { _selectedFilterActivity.value = activity }
    fun setSortOption(option: SortOption) { _sortOption.value = option }

    fun toggleDarkTheme(enabled: Boolean) {
        prefs.isDarkTheme = enabled
        _isDarkTheme.value = enabled
    }

    fun setThemePalette(palette: ThemePalette) {
        prefs.themePalette = palette
        _themePalette.value = palette
    }

    fun setReminders(enabled: Boolean, intervalHours: Long = _reminderIntervalHours.value) {
        prefs.remindersEnabled = enabled
        prefs.reminderIntervalHours = intervalHours
        _remindersEnabled.value = enabled
        _reminderIntervalHours.value = intervalHours

        if (enabled) {
            WorkoutReminderWorker.schedule(getApplication(), intervalHours)
        } else {
            WorkoutReminderWorker.cancel(getApplication())
        }
    }

    suspend fun getExportText(asCsv: Boolean): String {
        val list = repository.getAllWorkoutsForExport(_currentUserId.value)
        return if (asCsv) ExportManager.buildCsvContent(list) else ExportManager.buildTxtContent(list)
    }
}
