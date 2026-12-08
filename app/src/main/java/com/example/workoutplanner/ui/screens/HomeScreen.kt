package com.example.workoutplanner.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.workoutplanner.domain.logic.CalorieCalculator
import com.example.workoutplanner.domain.model.WorkoutGoal
import com.example.workoutplanner.ui.components.GlassCard
import com.example.workoutplanner.ui.components.TripleActivityRings
import com.example.workoutplanner.ui.viewmodel.AuthUiState
import com.example.workoutplanner.ui.viewmodel.AuthViewModel
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authState: AuthUiState,
    authViewModel: AuthViewModel,
    workoutViewModel: WorkoutViewModel,
    onStartWorkout: () -> Unit,
    onStartEmptyWorkout: () -> Unit,
    onCreateProgram: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val profile by workoutViewModel.userProfile.collectAsState()
    val workouts by workoutViewModel.filteredWorkouts.collectAsState()
    val programs by workoutViewModel.programs.collectAsState()
    val waterMl by workoutViewModel.waterMlToday.collectAsState()

    val rank = remember(workouts) { CalorieCalculator.calculateRank(workouts) }
    val streakDays = remember(workouts) { CalorieCalculator.calculateStreakDays(workouts) }
    val weekDays = remember(workouts) { CalorieCalculator.getWeekActivity(workouts) }

    val currentGoal = WorkoutGoal.entries.find { it.title == profile.goal } ?: WorkoutGoal.MAINTENANCE
    val guide = CalorieCalculator.getGoalGuide(currentGoal, profile.weightKg)
    var showFullArticle by remember { mutableStateOf(false) }

    val todayCalStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
    }
    val todayWorkouts = workouts.filter { it.timestamp >= todayCalStart }
    val todayCalories = todayWorkouts.sumOf { it.caloriesBurned }
    val todayTonnage = todayWorkouts.sumOf { it.totalVolumeKg }

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Доброе утро"
            in 12..17 -> "Добрый день"
            else -> "Добрый вечер"
        }
    }

    if (authState.showWelcomeDialog) {
        Dialog(onDismissRequest = { authViewModel.dismissWelcomeDialog() }) {
            Surface(shape = MaterialTheme.shapes.large, tonalElevation = 6.dp) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Поздравляем!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { authViewModel.dismissWelcomeDialog() }) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Добро пожаловать, ${authState.welcomeNickname.ifBlank { profile.nickname }}!",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Вы успешно зарегистрировались в Workout Planner. Ваша цель «${profile.goal}» настроена!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout Planner", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Приветствие + Ранг атлета на отдельной строке (никогда не сжимается!)
            GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
                Text(
                    text = "$greeting, ${profile.nickname}!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Цель: ${profile.goal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${rank.title} • Ур.${rank.level}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        "${rank.currentXp} / ${rank.nextLevelXp} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { rank.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            // 2. Календарь активности недели и Серия дней (Streak)
            GlassCard(glowColor = Color(0xFFFF6D00)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Календарь недели",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFF6D00).copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFFF6D00),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Серия: $streakDays дн.",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFF6D00),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { day ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (day.hasWorkout) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    )
                                    .then(
                                        if (day.isToday) Modifier.border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.secondary,
                                            CircleShape
                                        ) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (day.hasWorkout || day.isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (day.hasWorkout) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // 3. Тройное кольцо активности за сегодня (с мягким свечением)
            GlassCard(glowColor = MaterialTheme.colorScheme.secondary) {
                Text(
                    "Активность сегодня",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                TripleActivityRings(
                    caloriesToday = todayCalories,
                    tonnageToday = todayTonnage,
                    waterLitersToday = waterMl / 1000.0,
                    waterGoal = guide.waterLitersPerDay
                )
            }

            // 4. Быстрый трекер воды и веса
            GlassCard(glowColor = Color(0xFF00E5FF)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Вода: ${String.format("%.2f", waterMl / 1000.0)} / ${guide.waterLitersPerDay} л",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    TextButton(onClick = { workoutViewModel.resetWater() }) {
                        Text("Сброс")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { workoutViewModel.addWater(250) },
                        modifier = Modifier.weight(1f)
                    ) { Text("+250 мл") }
                    FilledTonalButton(
                        onClick = { workoutViewModel.addWater(500) },
                        modifier = Modifier.weight(1f)
                    ) { Text("+500 мл") }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Вес тела: ${profile.weightKg} кг", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { workoutViewModel.adjustWeight(-0.5) }) { Text("-0.5") }
                        OutlinedButton(onClick = { workoutViewModel.adjustWeight(0.5) }) { Text("+0.5") }
                    }
                }
            }

            // 5. Кнопки тренировок и программ
            Button(
                onClick = onStartWorkout,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Выбрать упражнение (42)")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onStartEmptyWorkout,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Пустая трен.")
                }
                OutlinedButton(
                    onClick = onCreateProgram,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ListAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Создать прогр.")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenPrograms,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Программы (${programs.size})")
                }
                FilledTonalButton(
                    onClick = onOpenHistory,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("История")
                }
            }

            // 6. Рекомендации под цель
            GlassCard(
                modifier = Modifier.animateContentSize(),
                glowColor = MaterialTheme.colorScheme.tertiary
            ) {
                Text(
                    "Рекомендации: ${currentGoal.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(guide.nutritionSummary, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        guide.foods.forEach { food ->
                            Text("• $food", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                TextButton(onClick = { showFullArticle = !showFullArticle }) {
                    Text(if (showFullArticle) "Скрыть статью" else "Статья: ${guide.articleTitle}")
                }
                if (showFullArticle) {
                    Text(guide.articleBody, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
