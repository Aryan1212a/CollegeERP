package com.example.collegeerp.ui.screens.attendance

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.collegeerp.ui.navigation.AttendanceTab
import com.example.collegeerp.ui.viewmodel.AttendanceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ceil

@Composable
fun AttendanceRootScreen(
    viewModel: AttendanceViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold { padding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding),
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { full -> full / 3 },
                    animationSpec = tween(280)
                ) + fadeIn(animationSpec = tween(280))
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { full -> -full / 4 },
                    animationSpec = tween(240)
                ) + fadeOut(animationSpec = tween(240))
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
                    animationSpec = tween(240)
                ) + fadeOut(animationSpec = tween(240))
            }
        ) {
            composable("dashboard") {
                AttendanceDashboard(
                    viewModel = viewModel,
                    onNavigate = { route -> navController.navigate(route) },
                    onLogout = onLogout
                )
            }
            composable(AttendanceTab.Today.route) {
                TodayAttendanceScreen(viewModel)
            }
            composable(AttendanceTab.Subject.route) {
                SubjectAttendanceScreen(viewModel)
            }
            composable(AttendanceTab.Overall.route) {
                OverallAttendanceScreen(viewModel)
            }
            composable(AttendanceTab.Timetable.route) {
                TimetableScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun AttendanceDashboard(
    viewModel: AttendanceViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val today by viewModel.attendance.collectAsState()
    val subject by viewModel.subjectAttendance.collectAsState()
    val overall by viewModel.overallAttendance.collectAsState()
    val timetable by viewModel.timetable.collectAsState()
    val loading by viewModel.loading.collectAsState()
    var expandingTab by remember { mutableStateOf<AttendanceTab?>(null) }
    val scope = rememberCoroutineScope()

    val (todayPresent, todayAbsent) = remember(today) {
        var present = 0
        var absent = 0
        today.forEach { item ->
            val tag = item.Tag.lowercase(Locale.getDefault())
            when {
                tag.startsWith("p") || tag.contains("present") -> present += 1
                tag.startsWith("a") || tag.contains("absent") -> absent += 1
            }
        }
        present to absent
    }

    val overallPresent = overall?.Present?.toIntOrNull() ?: 0
    val overallTotal = overall?.Total?.toIntOrNull() ?: 0
    val overallAbsent = (overallTotal - overallPresent).coerceAtLeast(0)
    val overallPercent = if (overallTotal == 0) 0.0
    else (overallPresent * 100.0 / overallTotal)
    val overallSkip = if (overallTotal == 0) 0
    else ((overallPresent * 4 / 3.0) - overallTotal).toInt().coerceAtLeast(0)
    val overallAttend = if (overallTotal == 0) 0
    else ceil((3.0 * overallTotal) - (4.0 * overallPresent)).toInt().coerceAtLeast(0)
    val todayTotal = todayPresent + todayAbsent
    val todayPercent = if (todayTotal == 0) 0.0 else (todayPresent * 100.0 / todayTotal)
    val refreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = { viewModel.refreshAllData() }
    )

    fun openWithExpand(tab: AttendanceTab) {
        if (expandingTab != null) return
        scope.launch {
            expandingTab = tab
            delay(260)
            onNavigate(tab.route)
            expandingTab = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(refreshState)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardCard(
                    title = "Today",
                    modifier = Modifier.weight(1f),
                    onClick = { openWithExpand(AttendanceTab.Today) }
                ) {
                    AttendancePieChart(
                        present = todayPresent,
                        absent = todayAbsent,
                        showPercent = true,
                        percentText = String.format(Locale.getDefault(), "%.2f%%", todayPercent)
                    )
                    Text("Present: $todayPresent", style = MaterialTheme.typography.bodySmall)
                    Text("Absent: $todayAbsent", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Today: ${String.format(Locale.getDefault(), "%.2f%%", todayPercent)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                DashboardCard(
                    title = "Overall",
                    modifier = Modifier.weight(1f),
                    onClick = { openWithExpand(AttendanceTab.Overall) }
                ) {
                    AttendancePieChart(
                        present = overallPresent,
                        absent = overallAbsent,
                        showPercent = true,
                        percentText = String.format(Locale.getDefault(), "%.2f%%", overallPercent)
                    )
                    Text(
                        "Present: $overallPresent / $overallTotal",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (overallPercent <= 75.0) {
                        Text(
                            "Need attend: $overallAttend",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            "Can skip: $overallSkip",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardCard(
                    title = "Subject",
                    modifier = Modifier.weight(1f),
                    onClick = { openWithExpand(AttendanceTab.Subject) }
                ) {
                    Text(
                        "Subjects: ${subject.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                DashboardCard(
                    title = "Timetable",
                    modifier = Modifier.weight(1f),
                    onClick = { openWithExpand(AttendanceTab.Timetable) }
                ) {
                    Text(
                        "Entries: ${timetable.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Logout")
            }
        }

        PullRefreshIndicator(
            refreshing = loading,
            state = refreshState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        )
        FullScreenExpandOverlay(expandingTab = expandingTab)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardCard(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(190.dp)
            .widthIn(min = 140.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun FullScreenExpandOverlay(expandingTab: AttendanceTab?) {
    AnimatedVisibility(
        visible = expandingTab != null,
        enter = fadeIn(animationSpec = tween(120)) + scaleIn(
            animationSpec = tween(260),
            initialScale = 0.82f
        ),
        exit = fadeOut(animationSpec = tween(90)) + scaleOut(
            animationSpec = tween(90),
            targetScale = 1.02f
        )
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.large
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = expandingTab?.title.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

@Composable
private fun AttendancePieChart(
    present: Int,
    absent: Int,
    showPercent: Boolean,
    percentText: String = ""
) {
    val total = (present + absent).coerceAtLeast(0)
    val presentSweep = if (total == 0) 0f else (present.toFloat() / total) * 360f
    val animatedPresentSweep by animateFloatAsState(
        targetValue = presentSweep,
        animationSpec = tween(durationMillis = 900),
        label = "pieSweepAnimation"
    )
    val stroke = Stroke(width = 18f, cap = StrokeCap.Round)
    val chartSize = 90.dp

    Box(modifier = Modifier.size(chartSize)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (total == 0) {
                drawArc(
                    color = Color(0xFFB0B0B0),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    size = size,
                    style = stroke
                )
            } else {
                drawArc(
                    color = Color(0xFF2E7D32),
                    startAngle = -90f,
                    sweepAngle = animatedPresentSweep,
                    useCenter = false,
                    size = size,
                    style = stroke
                )
                drawArc(
                    color = Color(0xFFC62828),
                    startAngle = -90f + animatedPresentSweep,
                    sweepAngle = 360f - animatedPresentSweep,
                    useCenter = false,
                    size = size,
                    style = stroke
                )
            }
        }
        if (showPercent && total > 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(percentText, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
