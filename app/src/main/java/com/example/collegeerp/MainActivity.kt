package com.example.collegeerp

import com.example.collegeerp.ui.screens.attendance.TodayAttendanceScreen
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.collegeerp.ui.navigation.NavGraph
import com.example.collegeerp.ui.screens.auth.LoginScreen
import com.example.collegeerp.ui.theme.CollegeERPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CollegeERPTheme {
                NavGraph()
            }
        }



    }
}
