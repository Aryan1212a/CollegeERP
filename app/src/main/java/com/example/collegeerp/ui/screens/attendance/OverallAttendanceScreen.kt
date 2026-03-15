package com.example.collegeerp.ui.screens.attendance

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun OverallAttendanceScreen(viewModel: AttendanceViewModel) {

    val overall by viewModel.overallAttendance.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val lastUpdated by viewModel.overallUpdated.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOverallAttendance()
    }

    val formattedUpdated = remember(lastUpdated) {
        lastUpdated?.let {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
        }
    }
    val refreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = { viewModel.loadOverallAttendance(force = true) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(refreshState),
        contentAlignment = Alignment.Center
    ) {
        when {
            loading && overall == null -> androidx.compose.material3.CircularProgressIndicator()
            overall == null -> Text("No overall attendance data")
            else -> {
                val present = overall!!.Present.toIntOrNull() ?: 0
                val total = overall!!.Total.toIntOrNull() ?: 0
                val percentage =
                    if (total == 0) 0
                    else (present * 100 / total)

                Column {
                    Text("Overall Attendance", style = MaterialTheme.typography.titleLarge)
                    if (formattedUpdated != null) {
                        Text(
                            "Last updated: $formattedUpdated",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text("Present: $present")
                    Text("Total: $total")
                    Text("Percentage: $percentage%")
                }
            }
        }

        PullRefreshIndicator(
            refreshing = loading,
            state = refreshState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        )
    }
}
