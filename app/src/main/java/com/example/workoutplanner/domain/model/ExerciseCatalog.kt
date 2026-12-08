package com.example.workoutplanner.domain.model

import com.example.workoutplanner.domain.model.MuscleGroup.*
import com.example.workoutplanner.domain.model.WorkoutGoal.*

object ExerciseCatalog {
    val allExercises: List<ExerciseDefinition> = listOf(
        // ГРУДЬ (6)
        ExerciseDefinition("chest_1", "Жим гантелями лежа", CHEST, "Гантели", 6.0, false, setOf(MUSCLE_GAIN, STRENGTH, MAINTENANCE)),
        ExerciseDefinition("chest_2", "Жим штанги лежа", CHEST, "Штанга", 6.2, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("chest_3", "Жим на наклонной скамье", CHEST, "Штанга / Гантели", 6.0, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("chest_4", "Разводка гантелей лежа", CHEST, "Гантели", 5.0, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("chest_5", "Кроссовер в блоке", CHEST, "Блок", 5.2, false, setOf(MUSCLE_GAIN, WEIGHT_LOSS, MAINTENANCE)),
        ExerciseDefinition("chest_6", "Отжимания от пола", CHEST, "Свой вес", 5.5, true, setOf(WEIGHT_LOSS, MAINTENANCE, ENDURANCE)),

        // СПИНА (7)
        ExerciseDefinition("back_1", "Вертикальная тяга (Блок)", BACK, "Блок", 5.5, false, setOf(MUSCLE_GAIN, MAINTENANCE, WEIGHT_LOSS)),
        ExerciseDefinition("back_2", "Вертикальная тяга обратным хватом", BACK, "Блок", 5.5, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("back_3", "Горизонтальная тяга блока", BACK, "Блок", 5.8, false, setOf(MUSCLE_GAIN, STRENGTH, MAINTENANCE)),
        ExerciseDefinition("back_4", "Тяга штанги в наклоне", BACK, "Штанга", 6.5, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("back_5", "Тяга гантели одной рукой", BACK, "Гантель", 5.8, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("back_6", "Подтягивания на перекладине", BACK, "Свой вес", 6.0, true, setOf(STRENGTH, MUSCLE_GAIN, MAINTENANCE, ENDURANCE)),
        ExerciseDefinition("back_7", "Гиперэкстензия", BACK, "Свой вес", 4.5, true, setOf(MAINTENANCE, WEIGHT_LOSS)),

        // НОГИ (9)
        ExerciseDefinition("legs_1", "Приседания со штангой", LEGS, "Штанга", 6.8, false, setOf(STRENGTH, MUSCLE_GAIN)),
        ExerciseDefinition("legs_2", "Становая тяга", LEGS, "Штанга", 7.2, false, setOf(STRENGTH, MUSCLE_GAIN)),
        ExerciseDefinition("legs_3", "Приседания без веса", LEGS, "Свой вес", 5.8, true, setOf(WEIGHT_LOSS, ENDURANCE, MAINTENANCE)),
        ExerciseDefinition("legs_4", "Жим ногами в тренажере", LEGS, "Тренажер", 6.0, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("legs_5", "Выпады с гантелями", LEGS, "Гантели", 6.2, false, setOf(WEIGHT_LOSS, MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("legs_6", "Румынская тяга с гантелями", LEGS, "Гантели", 6.0, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("legs_7", "Разгибание ног сидя", LEGS, "Тренажер", 4.8, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("legs_8", "Сгибание ног лежа", LEGS, "Тренажер", 4.8, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("legs_9", "Подъем на носки (икры)", LEGS, "Тренажер / Гантели", 4.2, false, setOf(MUSCLE_GAIN, MAINTENANCE)),

        // ПЛЕЧИ (5)
        ExerciseDefinition("sh_1", "Армейский жим штанги", SHOULDERS, "Штанга", 6.0, false, setOf(STRENGTH, MUSCLE_GAIN)),
        ExerciseDefinition("sh_2", "Жим гантелей сидя", SHOULDERS, "Гантели", 5.8, false, setOf(MUSCLE_GAIN, STRENGTH, MAINTENANCE)),
        ExerciseDefinition("sh_3", "Махи гантелями в стороны", SHOULDERS, "Гантели", 4.8, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("sh_4", "Тяга штанги к подбородку", SHOULDERS, "Штанга", 5.2, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("sh_5", "Обратная разводка в тренажере", SHOULDERS, "Тренажер", 4.5, false, setOf(MAINTENANCE, MUSCLE_GAIN)),

        // РУКИ (6)
        ExerciseDefinition("arm_1", "Сгибание рук с гантелями (Бицепс)", ARMS, "Гантели", 4.5, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("arm_2", "Сгибание рук с EZ-штангой", ARMS, "Штанга", 4.8, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("arm_3", "Молотки с гантелями", ARMS, "Гантели", 4.5, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("arm_4", "Французский жим (Трицепс)", ARMS, "Штанга", 4.8, false, setOf(MUSCLE_GAIN, STRENGTH)),
        ExerciseDefinition("arm_5", "Разгибание на трицепс в блоке", ARMS, "Блок", 4.5, false, setOf(MUSCLE_GAIN, MAINTENANCE)),
        ExerciseDefinition("arm_6", "Отжимания на брусьях", ARMS, "Свой вес", 5.8, true, setOf(STRENGTH, MUSCLE_GAIN, ENDURANCE)),

        // ПРЕСС (4)
        ExerciseDefinition("core_1", "Скручивания на пресс", CORE, "Свой вес", 4.5, true, setOf(WEIGHT_LOSS, MAINTENANCE, ENDURANCE)),
        ExerciseDefinition("core_2", "Подъем ног в висе", CORE, "Свой вес", 5.2, true, setOf(WEIGHT_LOSS, STRENGTH, MAINTENANCE)),
        ExerciseDefinition("core_3", "Велосипед на пресс", CORE, "Свой вес", 5.0, true, setOf(WEIGHT_LOSS, ENDURANCE)),
        ExerciseDefinition("core_4", "Русский твист с гантелью", CORE, "Гантель", 5.0, false, setOf(WEIGHT_LOSS, MAINTENANCE)),

        // КАРДИО И ФУНКЦИОНАЛ (5) — итого 42 упражнения!
        ExerciseDefinition("cardio_1", "Скакалка (прыжки)", CARDIO, "Скакалка", 11.0, true, setOf(WEIGHT_LOSS, ENDURANCE, MAINTENANCE)),
        ExerciseDefinition("cardio_2", "Бег (дорожка / улица)", CARDIO, "Кардио", 9.8, false, setOf(WEIGHT_LOSS, ENDURANCE, MAINTENANCE)),
        ExerciseDefinition("cardio_3", "Велосипед / Велотренажер", CARDIO, "Кардио", 7.5, false, setOf(WEIGHT_LOSS, ENDURANCE, MAINTENANCE)),
        ExerciseDefinition("cardio_4", "Плавание", CARDIO, "Бассейн", 8.0, false, setOf(WEIGHT_LOSS, ENDURANCE, MAINTENANCE)),
        ExerciseDefinition("cardio_5", "Берпи (Burpees)", CARDIO, "Свой вес", 10.0, true, setOf(WEIGHT_LOSS, ENDURANCE))
    )

    fun filterByGoal(goal: WorkoutGoal): List<ExerciseDefinition> {
        return if (goal == FREE) allExercises
        else allExercises.filter { goal in it.goals }
    }

    fun findById(id: String): ExerciseDefinition? = allExercises.find { it.id == id }
}
