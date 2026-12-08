package com.example.workoutplanner.utils

import android.content.Context
import android.net.Uri
import com.example.workoutplanner.data.local.WorkoutEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportManager {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    fun formatDuration(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }

    fun buildCsvContent(workouts: List<WorkoutEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("ID;Дата;Цель;Тренировка;Упражнений;Время;Подходы;Тоннаж (кг);Калории;Интенсивность;Заметка")
        workouts.forEach { w ->
            val dateStr = dateFormat.format(Date(w.timestamp))
            val cleanNote = w.notes.replace(";", ",").replace("\n", " ")
            sb.appendLine(
                "${w.id};$dateStr;${w.goal};${w.activityType};${w.exercisesCount};${formatDuration(w.durationSeconds)};" +
                    "${w.sets};${w.totalVolumeKg};${w.caloriesBurned};${w.intensity};$cleanNote"
            )
        }
        return sb.toString()
    }

    fun buildTxtContent(workouts: List<WorkoutEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("=== ИСТОРИЯ ТРЕНИРОВОК (WORKOUT PLANNER) ===")
        sb.appendLine("Всего записей: ${workouts.size}")
        sb.appendLine("Суммарно калорий: ${workouts.sumOf { it.caloriesBurned }.toInt()} ккал")
        sb.appendLine("Общий тоннаж: ${workouts.sumOf { it.totalVolumeKg }.toInt()} кг")
        sb.appendLine()
        workouts.forEachIndexed { index, w ->
            sb.appendLine("${index + 1}. ${dateFormat.format(Date(w.timestamp))} — ${w.activityType}")
            sb.appendLine("   Цель: ${w.goal} | Упражнений: ${w.exercisesCount} | Подходов: ${w.sets} | Время: ${formatDuration(w.durationSeconds)}")
            if (w.totalVolumeKg > 0) sb.appendLine("   Тоннаж: ${w.totalVolumeKg.toInt()} кг")
            if (w.bodyweightStats.isNotBlank()) sb.appendLine("   Повторения: ${w.bodyweightStats.replace("\n", ", ")}")
            sb.appendLine("   Сожжено: ${w.caloriesBurned} ккал (${w.intensity})")
            if (w.notes.isNotBlank()) sb.appendLine("   Заметка: ${w.notes}")
            sb.appendLine("---------------------------------------------")
        }
        return sb.toString()
    }

    fun writeToUri(context: Context, uri: Uri, content: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(content.toByteArray(Charsets.UTF_8))
        } ?: error("Не удалось открыть файл для записи")
    }
}
