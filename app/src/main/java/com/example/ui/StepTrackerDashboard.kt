package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailySteps
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepTrackerDashboard(
    viewModel: StepTrackerViewModel,
    modifier: Modifier = Modifier
) {
    val todayRecord by viewModel.todaySteps.collectAsStateWithLifecycle()
    val historyList by viewModel.stepHistory.collectAsStateWithLifecycle()
    val isSimulating by viewModel.isSimulating.collectAsStateWithLifecycle()

    var showResetDialog by remember { mutableStateOf(false) }
    var selectedBarDate by remember { mutableStateOf<String?>(null) }

    val todaySteps = todayRecord?.steps ?: 0
    val todayGoal = todayRecord?.goal ?: 8000

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STEP TRACKER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("reset_data_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset data",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. DATE HEADER
            item {
                DateHeaderSection()
            }

            // 2. MAIN PROGRESS RING
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularStepProgress(
                        steps = todaySteps,
                        goal = todayGoal
                    )
                }
            }

            // 3. QUICK STATS ROW (Calories, Distance, Duration)
            item {
                StatsRow(steps = todaySteps)
            }

            // 4. GOAL SETTING CARD
            item {
                GoalSettingCard(
                    currentGoal = todayGoal,
                    onGoalChange = { viewModel.updateTodayGoal(it) }
                )
            }

            // 5. WALK SIMULATOR CARD (Ideal for emulator testing)
            item {
                WalkSimulatorCard(
                    isSimulating = isSimulating,
                    onToggleSimulation = { viewModel.toggleSimulation() },
                    onManualWalk = { steps -> viewModel.incrementTodaySteps(steps) }
                )
            }

            // 6. HISTORICAL DATA VISUALIZATION CHART
            item {
                HistoryChartSection(
                    historyList = historyList,
                    todaySteps = todaySteps,
                    todayGoal = todayGoal,
                    selectedDate = selectedBarDate,
                    onSelectDate = { selectedBarDate = if (selectedBarDate == it) null else it }
                )
            }

            // Spacer bottom
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Tracker Data") },
            text = { Text("This will clear all daily activity records and reset step history. Are you sure you want to proceed?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllHistory()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DateHeaderSection() {
    val dateStr = remember {
        val sdf = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        sdf.format(Date())
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dateStr,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
        )
    }
}

@Composable
fun CircularStepProgress(
    steps: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val percentage = if (goal > 0) (steps.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "percentage"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)

    Box(
        modifier = modifier.size(250.dp),
        contentAlignment = Alignment.Center
    ) {
        // High polish custom gradient brush
        val gradientBrush = remember(primaryColor) {
            Brush.sweepGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.4f),
                    primaryColor,
                    primaryColor.copy(alpha = 0.8f),
                    primaryColor.copy(alpha = 0.4f)
                )
            )
        }

        Canvas(modifier = Modifier.size(240.dp)) {
            // Track circle
            drawCircle(
                color = trackColor,
                radius = size.minDimension / 2 - 12.dp.toPx(),
                style = Stroke(width = 20.dp.toPx())
            )

            // Progress Arc
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to primaryColor.copy(alpha = 0.6f),
                    0.5f to primaryColor,
                    1.0f to primaryColor,
                ),
                startAngle = -90f,
                sweepAngle = animatedPercentage * 360f,
                useCenter = false,
                style = Stroke(
                    width = 20.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }

        // Inner Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsWalk,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = String.format("%,d", steps),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif
                )
            )
            Text(
                text = "of %,d steps".format(goal),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            )
            val percentLabel = (percentage * 100).toInt()
            Spacer(modifier = Modifier.height(8.dp))
            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        text = "$percentLabel% Complete",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                border = null,
                modifier = Modifier.height(28.dp)
            )
        }
    }
}

@Composable
fun StatsRow(steps: Int) {
    val distanceKm = steps * 0.00076
    val caloriesKcal = steps * 0.04
    val minutesActive = steps / 100 // Estimate 100 steps per min brisk walking

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatItem(
            label = "Distance",
            value = "%.2f".format(distanceKm),
            unit = "km",
            icon = Icons.Outlined.SocialDistance,
            color = Color(0xFF0288D1),
            modifier = Modifier.weight(1f)
        )
        StatItem(
            label = "Calories",
            value = "%.0f".format(caloriesKcal),
            unit = "kcal",
            icon = Icons.Outlined.LocalFireDepartment,
            color = Color(0xFFE64A19),
            modifier = Modifier.weight(1f)
        )
        StatItem(
            label = "Active Time",
            value = "%d".format(minutesActive),
            unit = "mins",
            icon = Icons.Outlined.Timer,
            color = Color(0xFF388E3C),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GoalSettingCard(
    currentGoal: Int,
    onGoalChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Set Step Goal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Adjust daily activity benchmark target",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = { onGoalChange(currentGoal - 500) },
                    modifier = Modifier
                        .testTag("decrement_goal_btn")
                        .shadow(2.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease goal")
                }

                Text(
                    text = String.format("%,d steps", currentGoal),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )

                IconButton(
                    onClick = { onGoalChange(currentGoal + 500) },
                    modifier = Modifier
                        .testTag("increment_goal_btn")
                        .shadow(2.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increase goal")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Slider(
                value = currentGoal.toFloat(),
                onValueChange = { onGoalChange(it.toInt()) },
                valueRange = 2000f..20000f,
                steps = 35, // Increment of 500 steps
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_slider")
            )
        }
    }
}

@Composable
fun WalkSimulatorCard(
    isSimulating: Boolean,
    onToggleSimulation: () -> Unit,
    onManualWalk: (Int) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Walk Simulator",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    Text(
                        text = "Simulate active strides to test your progress!",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    )
                }

                val indicatorColor = if (isSimulating) Color(0xFF4CAF50) else Color.Gray
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            indicatorColor,
                            CircleShape
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleSimulation,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSimulating) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("is_simulating_toggle")
                ) {
                    val scale = if (isSimulating) pulseScale else 1f
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSimulating) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSimulating) "Stop Mocking" else "Auto-Walk Demo",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onManualWalk(1000) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("add_1k_steps_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("+1,000", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onManualWalk(5000) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("add_5k_steps_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("+5,000", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HistoryChartSection(
    historyList: List<DailySteps>,
    todaySteps: Int,
    todayGoal: Int,
    selectedDate: String?,
    onSelectDate: (String) -> Unit
) {
    // Generate standard/all dates in the history view
    // We combine the history list but also ensure the current day steps are appended if they fit
    val currentDayDate = remember {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.format(Date())
    }

    // Prepare elements to render: standard 7 days. Ensure we drop duplicates and only keep the latest 7 items
    val sortedItems = remember(historyList, todaySteps, todayGoal) {
        val merged = historyList.toMutableList()
        if (merged.none { it.date == currentDayDate }) {
            merged.add(DailySteps(currentDayDate, todaySteps, todayGoal))
        } else {
            // Update current date entry dynamically
            val index = merged.indexOfFirst { it.date == currentDayDate }
            if (index != -1) {
                merged[index] = DailySteps(currentDayDate, todaySteps, todayGoal)
            }
        }
        merged.sortedBy { it.date }.takeLast(7)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Historical Activity",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Past 7-day walk statistics & trend",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (sortedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No history log available yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            } else {
                val maxSteps = remember(sortedItems) {
                    val maxVal = sortedItems.maxOfOrNull { it.steps } ?: 10000
                    val maxGoal = sortedItems.maxOfOrNull { it.goal } ?: 8000
                    maxOf(maxVal, maxGoal, 1).toFloat()
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Interaction Details Bar
                    val selectedItem = sortedItems.find { it.date == selectedDate }
                    if (selectedItem != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatLongDate(selectedItem.date),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                                Text(
                                    text = "${selectedItem.steps} / ${selectedItem.goal} steps",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Tap on a column to inspect active details",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Normal
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Chart Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        sortedItems.forEach { item ->
                            val isSelected = item.date == selectedDate
                            val percentageOfMax = item.steps.toFloat() / maxSteps
                            val goalPercentageOfMax = item.goal.toFloat() / maxSteps

                            val columnWeight = 1f
                            Column(
                                modifier = Modifier
                                    .weight(columnWeight)
                                    .fillMaxHeight()
                                    .clickable { onSelectDate(item.date) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    // Backdrop Background column track
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(16.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    )

                                    // Goal marker (dotted outline indicator drawn on backdrop)
                                    val goalColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .width(16.dp)
                                    ) {
                                        val markerY = size.height * (1f - goalPercentageOfMax)
                                        // Draw small helper horizontal indicator on correct height
                                        drawLine(
                                            color = goalColor,
                                            start = Offset(0f, markerY),
                                            end = Offset(size.width, markerY),
                                            strokeWidth = 2f
                                        )
                                    }

                                    // Real steps filled bar
                                    val barColor = if (item.steps >= item.goal) {
                                        Color(0xFF4CAF50) // Emerald for goal reached
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                    val activeBarColor = if (isSelected) barColor.copy(alpha = 0.7f) else barColor

                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight(percentageOfMax.coerceAtLeast(0.04f))
                                            .width(16.dp)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(activeBarColor)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Date Label
                                Text(
                                    text = formatDayOfWeek(item.date),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Utility formatting functions
fun formatDayOfWeek(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = sdf.parse(dateStr) ?: return dateStr.takeLast(2)
        val outputSdf = SimpleDateFormat("EEE", Locale.getDefault())
        outputSdf.format(date)
    } catch (e: Exception) {
        dateStr.takeLast(2)
    }
}

fun formatLongDate(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = sdf.parse(dateStr) ?: return dateStr
        val outputSdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        outputSdf.format(date)
    } catch (e: Exception) {
        dateStr
    }
}
