package com.example.gokulahealth.ui.screens

import android.app.Application
import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.gokulahealth.viewmodel.MilkViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YieldGraphScreen(
    cattleId: Int,
    cattleName: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val milkViewModel: MilkViewModel = remember(cattleId) {
        MilkViewModel.Factory(cattleId).create(application)
    }

    val entries by milkViewModel.milkEntries.collectAsState()
    val monthlyAverage by milkViewModel.monthlyAverage.collectAsState()

    val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
    val recentEntries = entries.filter { it.date >= thirtyDaysAgo }.sortedBy { it.date }

    val dateFormatter = remember { SimpleDateFormat("dd/MM", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("📈 Yield Graph", fontWeight = FontWeight.Bold)
                        Text(
                            cattleName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "📊",
                    label = "Monthly Avg",
                    value = "%.1f L".format(monthlyAverage)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "📅",
                    label = "Entries",
                    value = "${recentEntries.size} days"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "🏆",
                    label = "Best Day",
                    value = if (recentEntries.isEmpty()) "—"
                    else "%.1f L".format(recentEntries.maxOf { it.totalLiters })
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                if (recentEntries.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📈", style = MaterialTheme.typography.displaySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No data for last 30 days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Add milk entries to see the graph",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        factory = { ctx ->
                            LineChart(ctx).apply {
                                description.isEnabled = false
                                setTouchEnabled(true)
                                isDragEnabled = true
                                setScaleEnabled(true)
                                setPinchZoom(true)
                                setDrawGridBackground(false)
                                legend.isEnabled = true
                                setBackgroundColor(Color.TRANSPARENT)

                                xAxis.apply {
                                    position = XAxis.XAxisPosition.BOTTOM
                                    granularity = 1f
                                    setDrawGridLines(false)
                                    textColor = Color.GRAY
                                    labelRotationAngle = -45f
                                }

                                axisLeft.apply {
                                    setDrawGridLines(true)
                                    gridColor = Color.LTGRAY
                                    textColor = Color.GRAY
                                    axisMinimum = 0f
                                }

                                axisRight.isEnabled = false
                            }
                        },
                        update = { chart ->
                            val labels = recentEntries.map {
                                dateFormatter.format(Date(it.date))
                            }

                            val totalEntries = recentEntries.mapIndexed { index, entry ->
                                Entry(index.toFloat(), entry.totalLiters)
                            }
                            val morningEntries = recentEntries.mapIndexed { index, entry ->
                                Entry(index.toFloat(), entry.morningLiters)
                            }
                            val eveningEntries = recentEntries.mapIndexed { index, entry ->
                                Entry(index.toFloat(), entry.eveningLiters)
                            }

                            val totalDataSet = LineDataSet(totalEntries, "Total (L)").apply {
                                color = Color.rgb(30, 136, 229)
                                setCircleColor(Color.rgb(30, 136, 229))
                                lineWidth = 2.5f
                                circleRadius = 4f
                                setDrawValues(false)
                                mode = LineDataSet.Mode.CUBIC_BEZIER
                            }

                            val morningDataSet = LineDataSet(morningEntries, "Morning").apply {
                                color = Color.rgb(255, 160, 0)
                                setCircleColor(Color.rgb(255, 160, 0))
                                lineWidth = 1.5f
                                circleRadius = 3f
                                setDrawValues(false)
                                mode = LineDataSet.Mode.CUBIC_BEZIER
                                enableDashedLine(10f, 5f, 0f)
                            }

                            val eveningDataSet = LineDataSet(eveningEntries, "Evening").apply {
                                color = Color.rgb(103, 58, 183)
                                setCircleColor(Color.rgb(103, 58, 183))
                                lineWidth = 1.5f
                                circleRadius = 3f
                                setDrawValues(false)
                                mode = LineDataSet.Mode.CUBIC_BEZIER
                                enableDashedLine(10f, 5f, 0f)
                            }

                            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                            chart.data = LineData(totalDataSet, morningDataSet, eveningDataSet)
                            chart.invalidate()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Trend analysis
            if (recentEntries.size >= 3) {
                val firstHalf = recentEntries.take(recentEntries.size / 2)
                    .map { it.totalLiters }.average()
                val secondHalf = recentEntries.takeLast(recentEntries.size / 2)
                    .map { it.totalLiters }.average()
                val trend = secondHalf - firstHalf

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (trend >= 0)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (trend >= 0) "📈" else "📉",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (trend >= 0) "Production Increasing"
                                else "Production Declining",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (trend >= 0)
                                    "Yield improved by %.1f L on average".format(trend)
                                else
                                    "Yield dropped by %.1f L — consider vet consultation"
                                        .format(-trend),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}