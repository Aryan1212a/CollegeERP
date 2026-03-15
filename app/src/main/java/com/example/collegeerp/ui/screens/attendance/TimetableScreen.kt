package com.example.collegeerp.ui.screens.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.collegeerp.data.model.TimetableEntry
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TimetableScreen(viewModel: AttendanceViewModel) {
    val timetable by viewModel.timetable.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val lastUpdated by viewModel.timetableUpdated.collectAsState()

    val weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    var selectedDay by remember { mutableStateOf("Monday") }

    LaunchedEffect(Unit) {
        viewModel.loadTimetable()
    }

    val formattedUpdated = remember(lastUpdated) {
        lastUpdated?.let {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
        }
    }

    val filteredItems = remember(timetable, selectedDay) {
        timetable.filter { item ->
            normalizeDay(item.Day) == normalizeDay(selectedDay)
        }
    }
    val refreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = { viewModel.loadTimetable(force = true) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(refreshState),
        contentAlignment = Alignment.Center
    ) {
        when {
            loading && timetable.isEmpty() -> androidx.compose.material3.CircularProgressIndicator()
            timetable.isEmpty() -> Text("No timetable data")
            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(weekdays) { day ->
                            FilterChip(
                                selected = selectedDay == day,
                                onClick = { selectedDay = day },
                                label = { Text(day.take(3)) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (formattedUpdated != null) {
                            item {
                                Text(
                                    "Last updated: $formattedUpdated",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (filteredItems.isEmpty()) {
                            item {
                                Text(
                                    text = "No classes for $selectedDay",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            itemsIndexed(filteredItems, key = { index, _ -> index }) { _, item ->
                                TimetableCard(item = item)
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

@Composable
private fun TimetableCard(item: TimetableEntry) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(item.Subject, style = MaterialTheme.typography.titleMedium)
            Text("Time: ${item.TImeSlot}", style = MaterialTheme.typography.bodyMedium)
            Text("Faculty: ${item.FacultyName}", style = MaterialTheme.typography.bodySmall)
            Text("Room: ${item.ShortName}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun normalizeDay(day: String): String {
    val d = day.trim().lowercase(Locale.getDefault())
    return when {
        d.startsWith("mon") -> "monday"
        d.startsWith("tue") -> "tuesday"
        d.startsWith("wed") -> "wednesday"
        d.startsWith("thu") -> "thursday"
        d.startsWith("fri") -> "friday"
        d.startsWith("sat") -> "saturday"
        else -> d
    }
}
