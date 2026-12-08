package com.example.workoutplanner.domain.logic

import com.example.workoutplanner.data.local.WorkoutEntity
import com.example.workoutplanner.domain.model.ActiveExerciseUi
import com.example.workoutplanner.domain.model.AthleteRank
import com.example.workoutplanner.domain.model.CalculationResult
import com.example.workoutplanner.domain.model.GoalGuide
import com.example.workoutplanner.domain.model.IntensityLevel
import com.example.workoutplanner.domain.model.WorkoutGoal
import java.util.Calendar
import kotlin.math.roundToInt

data class WeekDayStatus(
    val label: String,
    val hasWorkout: Boolean,
    val isToday: Boolean
)

object CalorieCalculator {

    fun calculateRank(workouts: List<WorkoutEntity>): AthleteRank {
        val totalVolume = workouts.sumOf { it.totalVolumeKg }
        val totalCalories = workouts.sumOf { it.caloriesBurned }
        val xp = (totalVolume * 0.25 + totalCalories * 0.5 + workouts.size * 50).toInt()

        return when {
            xp < 500 -> AthleteRank("Новичок", 1, xp, 500, (xp / 500f).coerceIn(0f, 1f))
            xp < 1500 -> AthleteRank("Боец", 2, xp, 1500, ((xp - 500) / 1000f).coerceIn(0f, 1f))
            xp < 3500 -> AthleteRank("Атлет", 3, xp, 3500, ((xp - 1500) / 2000f).coerceIn(0f, 1f))
            xp < 7000 -> AthleteRank("Титан", 4, xp, 7000, ((xp - 3500) / 3500f).coerceIn(0f, 1f))
            else -> AthleteRank("Легенда", 5, xp, xp, 1f)
        }
    }

    fun calculateStreakDays(workouts: List<WorkoutEntity>): Int {
        if (workouts.isEmpty()) return 0
        val dayKeys = workouts.map { dayKey(it.timestamp) }.toSet()
        val cal = Calendar.getInstance()
        val todayKey = dayKey(cal.timeInMillis)
        if (todayKey !in dayKeys) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var streak = 0
        while (dayKey(cal.timeInMillis) in dayKeys) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun getWeekActivity(workouts: List<WorkoutEntity>): List<WeekDayStatus> {
        val workoutDays = workouts.map { dayKey(it.timestamp) }.toSet()
        val todayKey = dayKey(System.currentTimeMillis())

        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val labels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        return labels.map { label ->
            val key = dayKey(cal.timeInMillis)
            val status = WeekDayStatus(
                label = label,
                hasWorkout = key in workoutDays,
                isToday = key == todayKey
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            status
        }
    }

    private fun dayKey(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun calculateSession(
        bodyWeightKg: Double,
        exercises: List<ActiveExerciseUi>,
        durationSeconds: Int,
        goal: WorkoutGoal,
        sessionTitle: String
    ): CalculationResult {
        val safeSeconds = durationSeconds.coerceAtLeast(1)
        val hours = safeSeconds / 3600.0
        val avgMet = if (exercises.isEmpty()) 5.0 else exercises.map { it.exercise.met }.average()

        var totalVolumeKg = 0.0
        var totalSets = 0
        val bodyweightLines = mutableListOf<String>()

        exercises.forEach { item ->
            val completedOrAll = item.sets.filter { it.isCompleted }.ifEmpty { item.sets }
            totalSets += completedOrAll.size

            if (item.exercise.isBodyweightRepsOnly) {
                val totalReps = completedOrAll.sumOf { it.repsText.toIntOrNull() ?: 0 }
                if (totalReps > 0) {
                    bodyweightLines.add("${item.exercise.title}: $totalReps раз (${completedOrAll.size} подх.)")
                }
            } else {
                completedOrAll.forEach { s ->
                    val w = s.weightText.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val r = s.repsText.toIntOrNull() ?: 0
                    totalVolumeKg += (w * r)
                }
            }
        }

        val roundedVolume = (totalVolumeKg * 10.0).roundToInt() / 10.0
        val metCalories = avgMet * bodyWeightKg * hours * goal.multiplier
        val volumeBonus = roundedVolume * 0.035
        val calories = ((metCalories + volumeBonus) * 10.0).roundToInt() / 10.0

        val intensity = when {
            calories < 180.0 && roundedVolume < 800.0 -> IntensityLevel.LOW
            calories <= 450.0 && roundedVolume <= 2800.0 -> IntensityLevel.MEDIUM
            else -> IntensityLevel.HIGH
        }

        val restAdvice = when (intensity) {
            IntensityLevel.LOW -> "24 часа до следующей сессии, сон 7–8 ч."
            IntensityLevel.MEDIUM -> "48 часов на восстановление целевых мышц, сон 8 ч."
            IntensityLevel.HIGH -> "48–72 часа отдыха для этих мышц, сон 8–9 ч и растяжка."
        }

        val waterAdvice = (((bodyWeightKg * 0.035 + (calories / 1000.0) * 0.4).coerceIn(1.8, 4.8)) * 10.0).roundToInt() / 10.0
        val bodyweightStats = bodyweightLines.joinToString("\n")

        val recommendation = buildString {
            append("Выполнено упражнений: ${exercises.size}, подходов: $totalSets. ")
            if (roundedVolume > 0) {
                append("Суммарный тоннаж: ${roundedVolume.toInt()} кг. ")
            }
            if (bodyweightStats.isNotBlank()) {
                append("\nПовторения без штанги:\n$bodyweightStats")
            }
            append("\n\nВосстановление: $restAdvice")
            append("\nВода сегодня: $waterAdvice л/день.")
        }

        return CalculationResult(
            caloriesBurned = calories,
            intensity = intensity,
            recommendation = recommendation,
            goal = goal,
            title = sessionTitle,
            durationSeconds = safeSeconds,
            exercisesCount = exercises.size,
            totalSets = totalSets,
            totalVolumeKg = roundedVolume,
            bodyweightStats = bodyweightStats,
            restHoursAdvice = restAdvice,
            waterLitersAdvice = waterAdvice
        )
    }

    fun getGoalGuide(goal: WorkoutGoal, bodyWeightKg: Double): GoalGuide {
        val water = (((bodyWeightKg * 0.035).coerceIn(1.5, 4.5)) * 10.0).roundToInt() / 10.0
        return when (goal) {
            WorkoutGoal.FREE -> GoalGuide(
                waterLitersPerDay = water,
                nutritionSummary = "Свободный режим: сбалансированное питание 3–4 раза в день, белок 1.5 г/кг.",
                foods = listOf("Курица, рыба, яйца", "Крупы и овощи", "Фрукты и орехи", "Достаточно чистой воды"),
                articleTitle = "Как комбинировать упражнения в свободной тренировке",
                articleBody = "Начинайте с крупных мышечных групп (ноги, спина, грудь), затем переходите к рукам и прессу, а завершайте 10–15 минутами кардио."
            )
            WorkoutGoal.WEIGHT_LOSS -> GoalGuide(
                waterLitersPerDay = water,
                nutritionSummary = "Дефицит 300–400 ккал/день, упор на белок (1.6 г/кг) и овощи.",
                foods = listOf("Куриная грудка и индейка", "Белая рыба и яйца", "Свежие овощи и зелень", "Гречка и овсянка утром"),
                articleTitle = "Как эффективно сжигать жир без потери мышц",
                articleBody = "Сочетайте 3 силовые тренировки в неделю со скакалкой или бегом по 20–30 минут. Пейте стакан воды за 20 минут до еды."
            )
            WorkoutGoal.MUSCLE_GAIN -> GoalGuide(
                waterLitersPerDay = water,
                nutritionSummary = "Профицит +300–400 ккал/день, белок 1.8–2.2 г/кг и сложные углеводы.",
                foods = listOf("Говядина, курица, лосось", "Творог, яйца, греческий йогурт", "Рис, макароны из твёрдых сортов, овсянка", "Орехи, авокадо и банан после зала"),
                articleTitle = "Правило прогрессии нагрузок для роста мышц",
                articleBody = "Старайтесь каждую неделю увеличивать общий тоннаж на 2–5% и закрывайте белково-углеводное окно в течение часа после тренировки."
            )
            WorkoutGoal.MAINTENANCE -> GoalGuide(
                waterLitersPerDay = water,
                nutritionSummary = "Сбалансированный рацион в норме калорий: 30% белки, 30% жиры, 40% углеводы.",
                foods = listOf("Рыба, птица, яйца", "Крупы и цельнозерновой хлеб", "Ягоды, фрукты и овощи", "Кисломолочные продукты"),
                articleTitle = "Стабильный ритм без выгорания",
                articleBody = "3 регулярные тренировки в неделю по 40–50 минут поддерживают тонус мышц, здоровье сердца и высокий уровень энергии."
            )
            WorkoutGoal.ENDURANCE -> GoalGuide(
                waterLitersPerDay = water + 0.3,
                nutritionSummary = "Повышенная доля сложных углеводов (50–55%) и электролиты.",
                foods = listOf("Овсянка, киноа, бурый рис", "Бананы и сухофрукты перед стартом", "Нежирное мясо и бобовые", "Изотоник или вода с лимоном"),
                articleTitle = "Пульсовые зоны и развитие выносливости",
                articleBody = "80% времени тренируйтесь в комфортной аэробной зоне, а 20% выделяйте на скакалку, берпи и интервальные ускорения."
            )
            WorkoutGoal.STRENGTH -> GoalGuide(
                waterLitersPerDay = water,
                nutritionSummary = "Достаток белка (2 г/кг), красное мясо и полноценное восстановление.",
                foods = listOf("Говядина и индейка", "Яйца и творог", "Картофель, гречка, рис", "Жирная рыба (Омега-3 для суставов)"),
                articleTitle = "Техника базовых движений и отдых между подходами",
                articleBody = "При работе с большими весами отдыхайте 2–3 минуты между подходами и всегда делайте разминочный сет."
            )
        }
    }
}
