package com.example.workoutplanner

import com.example.workoutplanner.domain.logic.CalorieCalculator
import com.example.workoutplanner.domain.model.ActiveExerciseUi
import com.example.workoutplanner.domain.model.ActiveSetUi
import com.example.workoutplanner.domain.model.ExerciseCatalog
import com.example.workoutplanner.domain.model.WorkoutGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun `catalog has more than 40 exercises`() {
        assertTrue(ExerciseCatalog.allExercises.size >= 40)
    }

    @Test
    fun `calculate session tonnage 40kg x 10 reps x 3 sets equals 1200kg`() {
        val press = ExerciseCatalog.findById("chest_1")!!
        val session = listOf(
            ActiveExerciseUi(
                uid = "1",
                exercise = press,
                sets = listOf(
                    ActiveSetUi(1, "40", "10", true),
                    ActiveSetUi(2, "40", "10", true),
                    ActiveSetUi(3, "40", "10", true)
                )
            )
        )
        val result = CalorieCalculator.calculateSession(
            bodyWeightKg = 75.0,
            exercises = session,
            durationSeconds = 900,
            goal = WorkoutGoal.MUSCLE_GAIN,
            sessionTitle = "Грудь"
        )
        assertEquals(1200.0, result.totalVolumeKg, 0.01)
        assertEquals(3, result.totalSets)
    }
}
