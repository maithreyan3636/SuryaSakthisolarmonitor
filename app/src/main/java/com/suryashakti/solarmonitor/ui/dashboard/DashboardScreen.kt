package com.suryashakti.solarmonitor.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suryashakti.solarmonitor.domain.EnergyCalculator
import com.suryashakti.solarmonitor.ui.EnergyViewModel
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: EnergyViewModel) {
    val todayLog by viewModel.todayLog.collectAsStateWithLifecycle()
    val weatherCondition by viewModel.weatherCondition.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    val generation = todayLog?.generationKwh ?: 0f
    val consumption = todayLog?.consumptionKwh ?: 0f
    val geiScore = EnergyCalculator.calculateGEIScore(generation, consumption)
    
    // For visualization ratios
    val maxExpected = 20f // Assume 20kWh is a high point for the scale
    val genRatio = (generation / maxExpected).coerceIn(0f, 1f)
    val consRatio = (consumption / maxExpected).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Surya-Shakti ☀",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            )
            Text(
                text = "Your Energy Independence Score",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Circular Meter
        CircularEnergyMeter(
            geiScore = geiScore,
            generationRatio = genRatio,
            consumptionRatio = consRatio
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Stat Cards Row
        StatCardsRow(generation, consumption, todayLog?.netSavings ?: 0f)

        Spacer(modifier = Modifier.height(24.dp))

        // Weather Toggle
        Text(
            text = "Current Weather Condition",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = listOf("Sunny", "Partly Cloudy", "Cloudy")
            options.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = weatherCondition == label,
                    onClick = { viewModel.updateWeather(label) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
                ) {
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Alerts
        AlertBanners(weatherCondition, generation, consumption)
    }
}

@Composable
fun StatCardsRow(generation: Float, consumption: Float, savings: Float) {
    val stats = listOf(
        StatData("Generation", "%.1f".format(generation), "kWh"),
        StatData("Consumption", "%.1f".format(consumption), "kWh"),
        StatData("Net Balance", "%.1f".format(generation - consumption), "kWh", isBalance = true),
        StatData("Estimated Savings", "₹%.2f".format(savings), "")
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(stats) { stat ->
            Card(
                modifier = Modifier.width(160.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stat.label, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stat.value,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (stat.isBalance) {
                            if (stat.value.toFloatOrNull() ?: 0f >= 0) Color.Green else Color.Red
                        } else MaterialTheme.colorScheme.onSurface
                    )
                    Text(stat.unit, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun AlertBanners(weather: String, generation: Float, consumption: Float) {
    val currentHour = LocalTime.now().hour
    val showPeakSun = weather == "Sunny" && currentHour in 10..15
    val showOverGeneration = generation > consumption

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedVisibility(visible = showPeakSun) {
            Banner(
                text = "⚡ Peak Sun — Run heavy appliances now!",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                animate = true
            )
        }

        AnimatedVisibility(visible = showOverGeneration) {
            Banner(
                text = "✅ Exporting surplus to grid: %.1f kWh".format(generation - consumption),
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            )
        }
    }
}

@Composable
fun Banner(
    text: String,
    containerColor: Color,
    contentColor: Color,
    animate: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "banner")
    val alpha by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor.copy(alpha = alpha), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = contentColor
        )
    }
}

data class StatData(val label: String, val value: String, val unit: String, val isBalance: Boolean = false)
