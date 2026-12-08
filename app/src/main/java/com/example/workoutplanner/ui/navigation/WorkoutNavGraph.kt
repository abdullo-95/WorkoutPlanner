package com.example.workoutplanner.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.workoutplanner.ui.screens.ActiveWorkoutScreen
import com.example.workoutplanner.ui.screens.AuthScreen
import com.example.workoutplanner.ui.screens.CreateProgramScreen
import com.example.workoutplanner.ui.screens.HistoryScreen
import com.example.workoutplanner.ui.screens.HomeScreen
import com.example.workoutplanner.ui.screens.ProfileScreen
import com.example.workoutplanner.ui.screens.ProgramsListScreen
import com.example.workoutplanner.ui.screens.RegisterStep1Screen
import com.example.workoutplanner.ui.screens.RegisterStep2Screen
import com.example.workoutplanner.ui.screens.ResultScreen
import com.example.workoutplanner.ui.screens.SettingsScreen
import com.example.workoutplanner.ui.screens.WorkoutDetailScreen
import com.example.workoutplanner.ui.screens.WorkoutSelectScreen
import com.example.workoutplanner.ui.viewmodel.AuthViewModel
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel
import com.example.workoutplanner.utils.ExportManager

@Composable
fun WorkoutNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    workoutViewModel: WorkoutViewModel
) {
    val authState by authViewModel.uiState.collectAsState()
    val isSessionActive by workoutViewModel.isSessionActive.collectAsState()
    val sessionTitle by workoutViewModel.sessionTitle.collectAsState()
    val secondsElapsed by workoutViewModel.sessionSecondsElapsed.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(authState.userId) {
        val uid = authState.userId
        if (uid != null) {
            workoutViewModel.setUserId(uid)
        }
    }

    val startDestination = if (authState.userId != null) Screen.Home.route else Screen.Auth.route
    val showMiniBar = isSessionActive &&
        currentRoute != Screen.ActiveWorkout.route &&
        currentRoute != Screen.Auth.route &&
        currentRoute != Screen.RegisterStep1.route &&
        currentRoute != Screen.RegisterStep2.route

    Column(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.weight(1f),
            enterTransition = {
                fadeIn(animationSpec = tween(260)) + slideInHorizontally(tween(260)) { it / 12 }
            },
            exitTransition = {
                fadeOut(animationSpec = tween(220))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(240))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(220)) + slideOutHorizontally(tween(220)) { it / 12 }
            }
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    authViewModel = authViewModel,
                    onAuthSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                    onOpenRegister = {
                        authViewModel.clearMessages()
                        navController.navigate(Screen.RegisterStep1.route)
                    }
                )
            }
            composable(Screen.RegisterStep1.route) {
                RegisterStep1Screen(
                    authViewModel = authViewModel,
                    onNext = { navController.navigate(Screen.RegisterStep2.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.RegisterStep2.route) {
                RegisterStep2Screen(
                    authViewModel = authViewModel,
                    onRegistrationDone = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    authState = authState,
                    authViewModel = authViewModel,
                    workoutViewModel = workoutViewModel,
                    onStartWorkout = { navController.navigate(Screen.WorkoutSelect.route) },
                    onStartEmptyWorkout = {
                        workoutViewModel.startEmptySession()
                        navController.navigate(Screen.ActiveWorkout.route)
                    },
                    onCreateProgram = { navController.navigate(Screen.CreateProgram.route) },
                    onOpenPrograms = { navController.navigate(Screen.ProgramsList.route) },
                    onOpenHistory = { navController.navigate(Screen.History.route) },
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    workoutViewModel = workoutViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.WorkoutSelect.route) {
                WorkoutSelectScreen(
                    workoutViewModel = workoutViewModel,
                    onStartExercise = { navController.navigate(Screen.ActiveWorkout.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.CreateProgram.route) {
                CreateProgramScreen(
                    workoutViewModel = workoutViewModel,
                    onSaved = {
                        navController.navigate(Screen.ProgramsList.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ProgramsList.route) {
                ProgramsListScreen(
                    workoutViewModel = workoutViewModel,
                    onStartProgram = { navController.navigate(Screen.ActiveWorkout.route) },
                    onCreateProgram = { navController.navigate(Screen.CreateProgram.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ActiveWorkout.route) {
                ActiveWorkoutScreen(
                    workoutViewModel = workoutViewModel,
                    onFinished = {
                        navController.navigate(Screen.Result.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Result.route) {
                ResultScreen(
                    workoutViewModel = workoutViewModel,
                    onDone = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onOpenHistory = {
                        navController.navigate(Screen.History.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
            composable(Screen.History.route) {
                HistoryScreen(
                    workoutViewModel = workoutViewModel,
                    onSelectWorkout = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("workoutId") { type = NavType.StringType })
            ) { backStackEntry ->
                val workoutId = backStackEntry.arguments?.getString("workoutId") ?: return@composable
                WorkoutDetailScreen(
                    workoutId = workoutId,
                    workoutViewModel = workoutViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    workoutViewModel = workoutViewModel,
                    onOpenProfile = { navController.navigate(Screen.Profile.route) },
                    onSignOut = {
                        workoutViewModel.cancelActiveSession()
                        authViewModel.signOut()
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Мини-панель активной тренировки внизу (при сворачивании)
        AnimatedVisibility(
            visible = showMiniBar,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable { navController.navigate(Screen.ActiveWorkout.route) },
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = sessionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Идёт тренировка • ${ExportManager.formatDuration(secondsElapsed)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (workoutViewModel.finishActiveSession()) {
                                navController.navigate(Screen.Result.route) {
                                    popUpTo(Screen.Home.route)
                                }
                            } else {
                                navController.navigate(Screen.ActiveWorkout.route)
                            }
                        }
                    ) {
                        Text("Закончить")
                    }
                }
            }
        }
    }
}
