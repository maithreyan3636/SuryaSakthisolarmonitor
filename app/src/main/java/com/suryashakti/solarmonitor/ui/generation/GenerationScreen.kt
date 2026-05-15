package com.suryashakti.solarmonitor.ui.generation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suryashakti.solarmonitor.domain.EnergyCalculator
import com.suryashakti.solarmonitor.ui.EnergyViewModel

@Composable
fun GenerationScreen(viewModel: EnergyViewModel) {
    var capacity by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    val weatherCondition by viewModel.weatherCondition.collectAsStateWithLifecycle()
    val history by viewModel.last30DaysLogs.collectAsStateWithLifecycle()

    val multiplier = EnergyCalculator.weatherMultiplier(weatherCondition)
    val estimatedGen = EnergyCalculator.calculateEstimatedGeneration(
        capacity.toFloatOrNull() ?: 0f,
        hours.toFloatOrNull() ?: 0f,
        multiplier
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Log Generation",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = capacity,
            onValueChange = { capacity = it },
            label = { Text("Panel capacity (kW)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = hours,
            onValueChange = { hours = it },
            label = { Text("Hours of sunlight today") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Estimated Generation", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "%.2f kWh".format(estimatedGen),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                SuggestionChip(
                    onClick = { },
                    label = { Text(weatherCondition) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.saveGeneration(
                    capacity.toFloatOrNull() ?: 0f,
                    hours.toFloatOrNull() ?: 0f
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = capacity.isNotEmpty() && hours.isNotEmpty()
        ) {
            Text("Log Today's Generation")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "History (Last 30 Days)",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        val maxGenInHistory = history.maxOfOrNull { it.generationKwh } ?: 1f

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(history) { log ->
                GenerationHistoryRow(log, maxGenInHistory)
            }
        }
    }
}

@Composable
fun GenerationHistoryRow(log: com.suryashakti.solarmonitor.data.db.EnergyLog, maxVal: Float) {
    val barWidthRatio = (log.generationKwh / maxVal).coerceIn(0.1f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(log.date, style = MaterialTheme.typography.bodySmall)
            Text("%.1f kWh".format(log.generationKwh), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(barWidthRatio)
                .height(8.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
        )
    }
}
