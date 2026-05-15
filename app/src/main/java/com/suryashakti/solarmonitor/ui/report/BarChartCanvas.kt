package com.suryashakti.solarmonitor.ui.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suryashakti.solarmonitor.data.db.EnergyLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BarChartCanvas(
    logs: List<EnergyLog>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = axisColor)
    
    // Reverse logs to show chronological order (left to right)
    val sortedLogs = logs.sortedBy { it.date }
    val maxSavings = sortedLogs.maxOfOrNull { it.netSavings }?.coerceAtLeast(10f) ?: 10f
    
    val todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    Box(modifier = modifier.padding(16.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val padding = 40.dp.toPx()
            
            val chartWidth = canvasWidth - padding * 1.5f
            val chartHeight = canvasHeight - padding * 2
            
            // Draw Axis
            drawLine(
                color = axisColor,
                start = Offset(padding, canvasHeight - padding),
                end = Offset(canvasWidth, canvasHeight - padding),
                strokeWidth = 2f
            )
            drawLine(
                color = axisColor,
                start = Offset(padding, padding),
                end = Offset(padding, canvasHeight - padding),
                strokeWidth = 2f
            )

            if (sortedLogs.isEmpty()) return@Canvas

            val barSpacing = chartWidth / sortedLogs.size
            val barWidth = barSpacing * 0.7f

            sortedLogs.forEachIndexed { index, log ->
                val barHeight = (log.netSavings / maxSavings) * chartHeight
                val x = padding + (index * barSpacing) + (barSpacing - barWidth) / 2
                val y = canvasHeight - padding - barHeight

                // Draw Bar
                drawRect(
                    color = primaryColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight)
                )

                // Highlight today
                if (log.date == todayDate) {
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // X-axis labels (every 5th)
                if (index % 5 == 0 || index == sortedLogs.size - 1) {
                    val dateLabel = log.date.substring(8) // Just day DD
                    val textLayoutResult = textMeasurer.measure(dateLabel, style = labelStyle)
                    drawText(
                        textLayoutResult,
                        topLeft = Offset(x + (barWidth / 2) - (textLayoutResult.size.width / 2), canvasHeight - padding + 5.dp.toPx())
                    )
                }
            }

            // Y-axis labels
            val yLabelCount = 4
            for (i in 0..yLabelCount) {
                val value = (maxSavings / yLabelCount) * i
                val yPos = canvasHeight - padding - (i * (chartHeight / yLabelCount))
                val label = "₹${value.toInt()}"
                val textLayoutResult = textMeasurer.measure(label, style = labelStyle)
                drawText(
                    textLayoutResult,
                    topLeft = Offset(padding - textLayoutResult.size.width - 5.dp.toPx(), yPos - (textLayoutResult.size.height / 2))
                )
            }
        }
    }
}
