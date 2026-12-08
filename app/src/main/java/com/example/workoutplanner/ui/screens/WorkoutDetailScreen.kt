package com.example.workoutplanner.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import com.example.workoutplanner.utils.ExportManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    workoutId: String,
    workoutViewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val workout by workoutViewModel.observeWorkout(workoutId).collectAsState(initial = null)
    val message by workoutViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val item = workout ?: return
    var durationMinText by remember(item.id) { mutableStateOf(item.durationMinutes.toString()) }
    var notes by remember(item.id) { mutableStateOf(item.notes) }
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            workoutViewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Детали тренировки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        workoutViewModel.deleteWorkout(item)
                        onBack()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(item.activityType, style = MaterialTheme.typography.titleLarge)
                    Text("Потрачено: ${item.caloriesBurned} ккал (${item.intensity})")
                    Text("Время: ${ExportManager.formatDuration(item.durationSeconds)}")
                    Text("Упражнений: ${item.exercisesCount} | Подходов: ${item.sets}")
                    if (item.totalVolumeKg > 0) {
                        Text(
                            "Общий тоннаж: ${item.totalVolumeKg.toInt()} кг",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    if (item.bodyweightStats.isNotBlank()) {
                        Text("Без веса: ${item.bodyweightStats}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Цель: ${item.goal} | Вес тела: ${item.weightKg} кг")
                    Text("Дата: ${dateFormat.format(Date(item.timestamp))}")
                    Text(
                        if (item.isSynced) "Синхронизировано с облаком" else "Локальная запись",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedTextField(
                value = durationMinText,
                onValueChange = { durationMinText = it },
                label = { Text("Длительность (минуты)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Заметка к тренировке") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { workoutViewModel.updateWorkoutDetails(item, durationMinText, notes) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить изменения")
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Рекомендации", style = MaterialTheme.typography.titleMedium)
                    Text(item.recommendation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
