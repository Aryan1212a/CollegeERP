package com.example.collegeerp.ui.screens.attendance

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.collegeerp.data.model.SubjectAttendance
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SubjectAttendanceScreen(viewModel: AttendanceViewModel) {
    val subjects by viewModel.subjectAttendance.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val lastUpdated by viewModel.subjectUpdated.collectAsState()
    var expandedSubject by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadSubjectAttendance()
    }

    val formattedUpdated = remember(lastUpdated) {
        lastUpdated?.let {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
        }
    }
    val refreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = { viewModel.loadSubjectAttendance(force = true) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(refreshState),
        contentAlignment = Alignment.Center
    ) {
        when {
            loading && subjects.isEmpty() -> androidx.compose.material3.CircularProgressIndicator()
            subjects.isEmpty() -> Text("No subject attendance data")
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (formattedUpdated != null) {
                        item {
                            Text(
                                "Last updated: $formattedUpdated",
                                modifier = Modifier.padding(horizontal = 4.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    itemsIndexed(subjects, key = { index, _ -> index }) { _, subject ->
                        SubjectAttendanceCard(
                            subject = subject,
                            isExpanded = expandedSubject == subject.NAME,
                            onClick = {
                                expandedSubject =
                                    if (expandedSubject == subject.NAME) null else subject.NAME
                            }
                        )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectAttendanceCard(
    subject: SubjectAttendance,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val present = subject.Present.toIntOrNull() ?: 0
    val total = subject.Total.toIntOrNull() ?: 0
    val percent = if (total == 0) 0f else (present * 100f / total)
    val progress = (percent / 100f).coerceIn(0f, 1f)
    val isSafe = percent >= 75f

    val canSkip = if (total == 0) 0
    else floor((present / 0.75) - total).toInt().coerceAtLeast(0)
    val needToAttend = if (total == 0) 0
    else ceil((3.0 * total) - (4.0 * present)).toInt().coerceAtLeast(0)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = subject.NAME,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Present $present / $total  (${String.format(Locale.getDefault(), "%.1f", percent)}%)",
                style = MaterialTheme.typography.bodyMedium
            )

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = if (isSafe) Color(0xFF2E7D32) else Color(0xFFC62828),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = if (isSafe) "Above 75% target" else "Below 75% target",
                color = if (isSafe) Color(0xFF2E7D32) else Color(0xFFC62828),
                style = MaterialTheme.typography.bodySmall
            )

            if (isExpanded) {
                if (isSafe) {
                    Text(
                        text = "Can skip $canSkip classes and stay above 75%",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "Attend next $needToAttend classes to reach 75%",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
