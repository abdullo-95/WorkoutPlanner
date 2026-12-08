package com.example.workoutplanner.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.workoutplanner.domain.model.ExerciseCatalog
import com.example.workoutplanner.ui.components.GlassCard
import com.example.workoutplanner.ui.theme.AuraBeast
import com.example.workoutplanner.ui.theme.AuraCalm
import com.example.workoutplanner.ui.theme.AuraWarm
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import com.example.workoutplanner.utils.ExportManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    workoutViewModel: WorkoutViewModel,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    val title by workoutViewModel.sessionTitle.collectAsState()
    val exercises by workoutViewModel.activeExercises.collectAsState()
    val secondsElapsed by workoutViewModel.sessionSecondsElapsed.collectAsState()
    val message by workoutViewModel.message.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var dialogSearch by remember { mutableStateOf("") }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            workoutViewModel.clearMessage()
        }
    }

    val completedSetsCount = exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    val liveVolumeKg = exercises.sumOf { ex ->
        if (ex.exercise.isBodyweightRepsOnly) 0.0
        else ex.sets.filter { it.isCompleted }.sumOf { s ->
            val w = s.weightText.replace(",", ".").toDoubleOrNull() ?: 0.0
            val r = s.repsText.toIntOrNull() ?: 0
            w * r
        }
    }.toInt()

    val targetAuraColor = when {
        liveVolumeKg >= 2500 -> AuraBeast
        liveVolumeKg >= 800 || completedSetsCount >= 4 -> AuraWarm
        else -> AuraCalm
    }
    val auraColor by animateColorAsState(
        targetValue = targetAuraColor,
        animationSpec = tween(600),
        label = "auraColor"
    )
    val auraLabel = when {
        liveVolumeKg >= 2500 -> "Режим зверя!"
        liveVolumeKg >= 800 || completedSetsCount >= 4 -> "Рабочий темп"
        else -> "Разминка"
    }

    if (showAddExerciseDialog) {
        val searchResults = remember(dialogSearch) {
            ExerciseCatalog.allExercises.filter {
                dialogSearch.isBlank() ||
                    it.title.contains(dialogSearch, ignoreCase = true) ||
                    it.muscleGroup.title.contains(dialogSearch, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Добавить упражнение") },
            text = {
                Column(modifier = Modifier.height(360.dp)) {
                    OutlinedTextField(
                        value = dialogSearch,
                        onValueChange = { dialogSearch = it },
                        placeholder = { Text("Поиск упражнения...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(searchResults, key = { it.id }) { ex ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        workoutViewModel.addExerciseToActiveSession(ex)
                                        showAddExerciseDialog = false
                                        dialogSearch = ""
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(muscleIcon(ex.muscleGroup), contentDescription = null)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(ex.title, style = MaterialTheme.typography.bodyMedium)
                                        Text(ex.muscleGroup.title, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) {
                    Text("Закрыть")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Свернуть")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (workoutViewModel.finishActiveSession()) {
                                onFinished()
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Закончить")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, auraColor),
                colors = CardDefaults.cardColors(containerColor = auraColor.copy(alpha = 0.14f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = auraColor.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "Аура: $auraLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = auraColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            ExportManager.formatDuration(secondsElapsed),
                            style = MaterialTheme.typography.titleLarge,
                            color = auraColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Объём", style = MaterialTheme.typography.labelSmall)
                            Text("$liveVolumeKg кг", style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Сеты", style = MaterialTheme.typography.labelSmall)
                            Text("$completedSetsCount", style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Упражнений", style = MaterialTheme.typography.labelSmall)
                            Text("${exercises.size}", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (exercises.isEmpty()) {
                    item {
                        GlassCard {
                            Text(
                                "Добавьте упражнение, чтобы начать тренировку",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                items(exercises, key = { it.uid }) { item ->
                    GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    muscleIcon(item.exercise.muscleGroup),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(item.exercise.title, style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(onClick = { workoutViewModel.removeExerciseFromActiveSession(item.uid) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Удалить упражнение",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("СЕТ", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
                            if (!item.exercise.isBodyweightRepsOnly) {
                                Text("KG", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                            }
                            Text("ПОВТ.", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                            Text("✓", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(42.dp))
                            if (item.sets.size > 1) {
                                Spacer(modifier = Modifier.width(34.dp))
                            }
                        }

                        item.sets.forEach { set ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${set.setNumber}", modifier = Modifier.width(22.dp))
                                if (!item.exercise.isBodyweightRepsOnly) {
                                    OutlinedTextField(
                                        value = set.weightText,
                                        onValueChange = {
                                            workoutViewModel.updateSet(item.uid, set.setNumber, weightText = it)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = set.repsText,
                                    onValueChange = {
                                        workoutViewModel.updateSet(item.uid, set.setNumber, repsText = it)
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledIconToggleButton(
                                    checked = set.isCompleted,
                                    onCheckedChange = { checked ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        workoutViewModel.updateSet(item.uid, set.setNumber, completed = checked)
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Готово")
                                }
                                if (item.sets.size > 1) {
                                    IconButton(
                                        onClick = {
                                            workoutViewModel.removeSetFromExercise(item.uid, set.setNumber)
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Удалить сет",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedButton(
                            onClick = { workoutViewModel.addSetToExercise(item.uid) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Добавить сет")
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showAddExerciseDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Добавить упражнение")
                    }
                }
            }
        }
    }
}
