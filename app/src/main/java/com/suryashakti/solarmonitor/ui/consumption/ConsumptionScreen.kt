package com.suryashakti.solarmonitor.ui.consumption

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suryashakti.solarmonitor.ui.EnergyViewModel

@Composable
fun ConsumptionScreen(viewModel: EnergyViewModel) {
    var prevReading by remember { mutableStateOf("") }
    var currReading by remember { mutableStateOf("") }
    var rateInput by remember { mutableStateOf("") }
    
    val todayLog by viewModel.todayLog.collectAsStateWithLifecycle()
    val currentRate by viewModel.perUnitRate.collectAsStateWithLifecycle()
    
    LaunchedEffect(currentRate) {
        if (rateInput.isEmpty()) {
            rateInput = currentRate.toString()
        }
    }

    val prev = prevReading.toFloatOrNull() ?: 0f
    val curr = currReading.toFloatOrNull() ?: 0f
    val rate = rateInput.toFloatOrNull() ?: currentRate
    
    val netConsumption = (curr - prev).coerceAtLeast(0f)
    val gridCost = netConsumption * rate
    val solarGen = todayLog?.generationKwh ?: 0f
    val solarSavings = minOf(solarGen, netConsumption) * rate
    
    val isError = curr < prev && currReading.isNotEmpty() && prevReading.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Consumption Tracker",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = prevReading,
            onValueChange = { prevReading = it },
            label = { Text("Previous meter reading (kWh)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = currReading,
            onValueChange = { currReading = it },
            label = { Text("Current meter reading (kWh)") },
            modifier = Modifier.fillMaxWidth(),
            isError = isError,
            supportingText = {
                if (isError) Text("Current reading must be greater than previous", color = MaterialTheme.colorScheme.error)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = rateInput,
            onValueChange = { 
                rateInput = it
                it.toFloatOrNull()?.let { r -> viewModel.updateRate(r) }
            },
            label = { Text("Per-unit rate (₹/kWh)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ResultRow("Net Consumption", "%.2f kWh".format(netConsumption))
                ResultRow("Grid Cost Today", "₹%.2f".format(gridCost))
                ResultRow("Potential Solar Savings", "₹%.2f".format(solarSavings), isHighlight = true)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.saveConsumption(prev, curr)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isError && prevReading.isNotEmpty() && currReading.isNotEmpty()
        ) {
            Text("Save Consumption Entry")
        }
    }
}

@Composable
fun ResultRow(label: String, value: String, isHighlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
