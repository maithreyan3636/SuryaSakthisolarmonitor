package com.suryashakti.solarmonitor.ui.report

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.suryashakti.solarmonitor.data.db.EnergyLog
import com.suryashakti.solarmonitor.ui.EnergyViewModel

@Composable
fun SavingsReportScreen(viewModel: EnergyViewModel) {
    val logs by viewModel.last30DaysLogs.collectAsStateWithLifecycle()
    
    val totalGen = logs.sumOf { it.generationKwh.toDouble() }.toFloat()
    val totalCons = logs.sumOf { it.consumptionKwh.toDouble() }.toFloat()
    val totalSavings = logs.sumOf { it.netSavings.toDouble() }.toFloat()
    val co2Offset = totalGen * 0.82f
    
    val overGenDays = logs.filter { it.generationKwh > it.consumptionKwh }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Savings Report",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Daily Savings (Last 30 Days)", style = MaterialTheme.typography.labelLarge)
                BarChartCanvas(
                    logs = logs,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Summary Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard("Total Gen", "%.1f".format(totalGen), "kWh", Modifier.weight(1f))
            SummaryCard("Total Cons", "%.1f".format(totalCons), "kWh", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryCard("Total Saved", "₹%.0f".format(totalSavings), "", Modifier.weight(1f), isHighlight = true)
            SummaryCard("CO₂ Offset", "%.1f".format(co2Offset), "kg", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (overGenDays.isNotEmpty()) {
            Text("Over-generation Table", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OverGenerationTable(overGenDays)
        }
    }
}

@Composable
fun SummaryCard(label: String, value: String, unit: String, modifier: Modifier = Modifier, isHighlight: Boolean = false) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Row(verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(unit, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun OverGenerationTable(days: List<EnergyLog>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Date", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text("Exported (kWh)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
            }
            Divider()
            days.forEach { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(day.date, style = MaterialTheme.typography.bodyMedium)
                    Text("%.2f".format(day.exportedKwh), color = androidx.compose.ui.graphics.Color.Green, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
