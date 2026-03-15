package com.example.collegeerp.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.collegeerp.data.local.UserPrefs
import com.example.collegeerp.ui.screens.attendance.AttendanceRootScreen
import com.example.collegeerp.ui.screens.auth.LoginScreen
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import com.example.collegeerp.ui.viewmodel.AttendanceViewModelFactory

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    val context = LocalContext.current.applicationContext
    val prefs = remember { UserPrefs(context) }

    val attendanceViewModel: AttendanceViewModel = viewModel(
        factory = AttendanceViewModelFactory(prefs)
    )

    NavHost(
        navController = navController,
        startDestination =
            if (prefs.isLoggedInBlocking()) "attendance" else "login",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { full -> full / 3 },
                animationSpec = tween(280)
            ) + fadeIn(animationSpec = tween(280))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { full -> -full / 4 },
                animationSpec = tween(220)
            ) + fadeOut(animationSpec = tween(220))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { full -> -full / 3 },
                animationSpec = tween(280)
            ) + fadeIn(animationSpec = tween(280))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { full -> full / 4 },
                animationSpec = tween(220)
            ) + fadeOut(animationSpec = tween(220))
        }

    ) {
        composable("login") {
            LoginScreen { id, pass, remember ->
                attendanceViewModel.login(id, pass, remember)
                navController.navigate("attendance") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }

        composable("attendance") {
            AttendanceRootScreen(
                viewModel = attendanceViewModel,
                onLogout = {
                    attendanceViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }

                    }
                }
            )


        }

    }
}
