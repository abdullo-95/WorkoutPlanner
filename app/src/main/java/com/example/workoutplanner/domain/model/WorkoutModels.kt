package com.example.workoutplanner.domain.model

enum class WorkoutGoal(val title: String, val multiplier: Double) {
    FREE("Свободный", 1.0),
    WEIGHT_LOSS("Похудение", 1.05),
    MUSCLE_GAIN("Набор массы", 0.95),
    MAINTENANCE("Поддержание формы", 1.0),
    ENDURANCE("Повышение выносливости", 1.1),
    STRENGTH("Развитие силы", 0.9)
}

enum class MuscleGroup(val title: String) {
    CHEST("Грудь"),
    BACK("Спина"),
    LEGS("Ноги"),
    SHOULDERS("Плечи"),
    ARMS("Руки"),
    CORE("Пресс"),
    CARDIO("Кардио")
}

data class ExerciseDefinition(
    val id: String,
    val title: String,
    val muscleGroup: MuscleGroup,
    val equipment: String,
    val met: Double,
    val isBodyweightRepsOnly: Boolean = false,
    val goals: Set<WorkoutGoal>
)

data class ActiveSetUi(
    val setNumber: Int,
    val weightText: String = "40",
    val repsText: String = "10",
    val isCompleted: Boolean = false
)

data class ActiveExerciseUi(
    val uid: String,
    val exercise: ExerciseDefinition,
    val sets: List<ActiveSetUi>
)

enum class IntensityLevel(val title: String) {
    LOW("Низкая интенсивность"),
    MEDIUM("Средняя интенсивность"),
    HIGH("Высокая интенсивность")
}

data class CalculationResult(
    val caloriesBurned: Double,
    val intensity: IntensityLevel,
    val recommendation: String,
    val goal: WorkoutGoal,
    val title: String,
    val durationSeconds: Int,
    val exercisesCount: Int,
    val totalSets: Int,
    val totalVolumeKg: Double,
    val bodyweightStats: String,
    val restHoursAdvice: String,
    val waterLitersAdvice: Double
)

data class GoalGuide(
    val waterLitersPerDay: Double,
    val nutritionSummary: String,
    val foods: List<String>,
    val articleTitle: String,
    val articleBody: String
)

data class AthleteRank(
    val title: String,
    val level: Int,
    val currentXp: Int,
    val nextLevelXp: Int,
    val progress: Float
)
