package com.example.collegeerp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AttendanceTab(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Today : AttendanceTab("today", "Today", Icons.Filled.Today)
    object Subject : AttendanceTab("subject", "Subject", Icons.Filled.MenuBook)
    object Overall : AttendanceTab("overall", "Overall", Icons.Filled.PieChart)
    object Timetable : AttendanceTab("timetable", "Timetable", Icons.Filled.Schedule)
}
