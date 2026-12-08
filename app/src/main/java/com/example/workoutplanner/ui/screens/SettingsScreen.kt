package com.example.workoutplanner.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.workoutplanner.notifications.NotificationHelper
import com.example.workoutplanner.ui.theme.ThemePalette
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import com.example.workoutplanner.utils.ExportManager
import kotlinx.coroutines.launch

private const val SUPPORT_EMAIL = "workoutplanner.support@gmail.com"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    workoutViewModel: WorkoutViewModel,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isDarkTheme by workoutViewModel.isDarkTheme.collectAsState()
    val currentPalette by workoutViewModel.themePalette.collectAsState()
    val remindersEnabled by workoutViewModel.remindersEnabled.collectAsState()
    val intervalHours by workoutViewModel.reminderIntervalHours.collectAsState()
    var showGuideDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            workoutViewModel.setReminders(true)
            NotificationHelper.showNotification(
                context,
                "Напоминания включены",
                "Мы напомним о тренировке каждые $intervalHours ч."
            )
        } else {
            scope.launch { snackbarHostState.showSnackbar("Нет разрешения на уведомления") }
        }
    }

    val csvExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            scope.launch {
                val content = workoutViewModel.getExportText(asCsv = true)
                ExportManager.writeToUri(context, it, content)
                    .onSuccess { snackbarHostState.showSnackbar("CSV файл сохранен") }
                    .onFailure { snackbarHostState.showSnackbar("Ошибка экспорта CSV") }
            }
        }
    }

    val txtExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            scope.launch {
                val content = workoutViewModel.getExportText(asCsv = false)
                ExportManager.writeToUri(context, it, content)
                    .onSuccess { snackbarHostState.showSnackbar("TXT файл сохранен") }
                    .onFailure { snackbarHostState.showSnackbar("Ошибка экспорта TXT") }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("Инструкция по приложению") },
            text = {
                Text(
                    "1. Главный экран: отслеживайте свой ранг, тройное кольцо активности (калории, тоннаж, вода) и быстро отмечайте выпитую воду (+250/+500 мл) или вес.\n\n" +
                        "2. Тренировки и программы: выбирайте из 42 упражнений, создавайте свои программы или запускайте пустую тренировку. Во время сессии работает живой таймер и аура интенсивности.\n\n" +
                        "3. Оформление: переключайте дизайнерские палитры («Кибер-Лайм», «Чёрное Золото», «Огненный Неон») прямо в настройках."
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("Понятно")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onOpenProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Person, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Профиль и параметры")
            }

            Text("Цветовая палитра", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemePalette.entries.forEach { palette ->
                    FilterChip(
                        selected = currentPalette == palette,
                        onClick = { workoutViewModel.setThemePalette(palette) },
                        label = { Text(palette.title) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Темная тема", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { workoutViewModel.toggleDarkTheme(it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Напоминания о тренировке", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            workoutViewModel.setReminders(enable)
                        }
                    }
                )
            }

            if (remindersEnabled) {
                Text("Частота напоминаний", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(12L to "Раз в 12 ч", 24L to "Раз в день", 48L to "Раз в 2 дня").forEach { (h, label) ->
                        FilterChip(
                            selected = intervalHours == h,
                            onClick = { workoutViewModel.setReminders(true, h) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Text("Экспорт истории", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { csvExportLauncher.launch("workouts_history.csv") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Экспорт CSV")
                }
                OutlinedButton(
                    onClick = { txtExportLauncher.launch("workouts_history.txt") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Экспорт TXT")
                }
            }

            Text("Справка и поддержка", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { showGuideDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Инструкция по использованию")
            }

            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$SUPPORT_EMAIL")
                        putExtra(Intent.EXTRA_SUBJECT, "Обращение по приложению Workout Planner")
                    }
                    runCatching { context.startActivity(intent) }.onFailure {
                        scope.launch {
                            snackbarHostState.showSnackbar("Напишите нам на: $SUPPORT_EMAIL")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Email, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Помощь ($SUPPORT_EMAIL)")
            }

            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти из аккаунта")
            }
        }
    }
}
