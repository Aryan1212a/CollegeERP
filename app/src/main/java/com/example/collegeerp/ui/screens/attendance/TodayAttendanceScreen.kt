package com.example.collegeerp.ui.screens.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TodayAttendanceScreen(viewModel: AttendanceViewModel) {
    val attendance by viewModel.attendance.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val lastUpdated by viewModel.todayUpdated.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadToday()
    }

    val formattedUpdated = remember(lastUpdated) {
        lastUpdated?.let {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
        }
    }

    val (presentCount, absentCount) = remember(attendance) {
        var p = 0
        var a = 0
        attendance.forEach { item ->
            val tag = item.Tag.lowercase(Locale.getDefault())
            when {
                tag.startsWith("p") || tag.contains("present") -> p += 1
                tag.startsWith("a") || tag.contains("absent") -> a += 1
            }
        }
        p to a
    }
    val total = presentCount + absentCount
    val percent = if (total == 0) 0.0 else (presentCount * 100.0 / total)
    val refreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = { viewModel.loadToday() }
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Today's Attendance") })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .pullRefresh(refreshState),
            contentAlignment = Alignment.Center
        ) {
            when {
                loading && attendance.isEmpty() -> androidx.compose.material3.CircularProgressIndicator()
                error != null && attendance.isEmpty() -> {
                    Text(
                        text = error ?: "Failed to load data",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                attendance.isEmpty() -> Text("No classes today")
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Today Summary",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Present: $presentCount | Absent: $absentCount",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Attendance: ${String.format(Locale.getDefault(), "%.1f", percent)}%",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (formattedUpdated != null) {
                                        Text(
                                            "Last updated: $formattedUpdated",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                        itemsIndexed(attendance, key = { index, _ -> index }) { _, item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        item.NAME.ifBlank { "Unknown Subject" },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "Status: ${item.Tag}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = loading,
                state = refreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
