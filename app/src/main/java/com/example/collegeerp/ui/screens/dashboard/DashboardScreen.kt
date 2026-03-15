package com.example.collegeerp.ui.screens.dashboard

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*

@Composable
fun DashboardScreen(onNavigate: (String) -> Unit = {}) {
    Column {
        Button(onClick = { onNavigate("today") }) {
            Text("Today Attendance")
        }
        Button(onClick = { onNavigate("subject") }) {
            Text("Subject Attendance")
        }
        Button(onClick = { onNavigate("weekly") }) {
            Text("Weekly Timetable")
        }
    }
}
