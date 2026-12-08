package com.example.workoutplanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workoutplanner.domain.model.IntensityLevel
import com.example.workoutplanner.ui.theme.IntensityHighBgDark
import com.example.workoutplanner.ui.theme.IntensityHighBgLight
import com.example.workoutplanner.ui.theme.IntensityLowBgDark
import com.example.workoutplanner.ui.theme.IntensityLowBgLight
import com.example.workoutplanner.ui.theme.IntensityMediumBgDark
import com.example.workoutplanner.ui.theme.IntensityMediumBgLight
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import com.example.workoutplanner.utils.ExportManager

@Composable
fun ResultScreen(
    workoutViewModel: WorkoutViewModel,
    onDone: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val result by workoutViewModel.lastResult.collectAsState()
    val isDark by workoutViewModel.isDarkTheme.collectAsState()

    val current = result ?: return

    val backgroundColor = when (current.intensity) {
        IntensityLevel.LOW -> if (isDark) IntensityLowBgDark else IntensityLowBgLight
        IntensityLevel.MEDIUM -> if (isDark) IntensityMediumBgDark else IntensityMediumBgLight
        IntensityLevel.HIGH -> if (isDark) IntensityHighBgDark else IntensityHighBgLight
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(current.intensity.title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text("${current.caloriesBurned} ккал", style = MaterialTheme.typography.displayMedium)
            Text(
                "${current.title} • ${ExportManager.formatDuration(current.durationSeconds)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Статистика тренировки", style = MaterialTheme.typography.titleMedium)
                    Text("Упражнений выполнено: ${current.exercisesCount}")
                    Text("Подходов: ${current.totalSets}")
                    Text("Время: ${ExportManager.formatDuration(current.durationSeconds)}")
                    if (current.totalVolumeKg > 0) {
                        Text(
                            "Общий тоннаж: ${current.totalVolumeKg.toInt()} кг",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (current.bodyweightStats.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Упражнения без веса:", style = MaterialTheme.typography.labelLarge)
                        Text(current.bodyweightStats, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Рекомендации", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(current.recommendation, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("На главный экран")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Перейти в историю")
            }
        }
    }
}
