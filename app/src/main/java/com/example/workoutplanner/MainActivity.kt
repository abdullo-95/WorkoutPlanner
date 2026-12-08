package com.example.workoutplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.workoutplanner.notifications.NotificationHelper
import com.example.workoutplanner.ui.navigation.WorkoutNavGraph
import com.example.workoutplanner.ui.theme.WorkoutPlannerTheme
import com.example.workoutplanner.ui.viewmodel.AuthViewModel
import com.example.workoutplanner.ui.viewmodel.WorkoutViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannel(this)

        setContent {
            val authViewModel: AuthViewModel = viewModel()
            val workoutViewModel: WorkoutViewModel = viewModel()
            val isDarkTheme by workoutViewModel.isDarkTheme.collectAsState()
            val palette by workoutViewModel.themePalette.collectAsState()
            val navController = rememberNavController()

            WorkoutPlannerTheme(darkTheme = isDarkTheme, palette = palette) {
                WorkoutNavGraph(
                    navController = navController,
                    authViewModel = authViewModel,
                    workoutViewModel = workoutViewModel
                )
            }
        }
    }
}
