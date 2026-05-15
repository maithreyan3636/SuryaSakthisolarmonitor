package com.suryashakti.solarmonitor.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CircularEnergyMeter(
    geiScore: Int,
    generationRatio: Float, // generation / maxExpected
    consumptionRatio: Float, // consumption / maxExpected
    modifier: Modifier = Modifier
) {
    val solarColor = MaterialTheme.colorScheme.primary
    val gridColor = Color.Gray
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val strokeWidth = 20.dp.toPx()
            val innerStrokeWidth = 15.dp.toPx()
            
            // Background circles
            drawCircle(
                color = backgroundColor,
                radius = size.minDimension / 2 - strokeWidth / 2,
                style = Stroke(width = strokeWidth)
            )
            drawCircle(
                color = backgroundColor,
                radius = size.minDimension / 2 - strokeWidth - innerStrokeWidth / 2 - 10.dp.toPx(),
                style = Stroke(width = innerStrokeWidth)
            )

            // Outer Ring: Solar Generation Ratio
            drawArc(
                color = solarColor,
                startAngle = -90f,
                sweepAngle = 360f * generationRatio.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Inner Ring: Grid Usage Ratio
            drawArc(
                color = gridColor,
                startAngle = -90f,
                sweepAngle = 360f * consumptionRatio.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(
                    strokeWidth + 10.dp.toPx(),
                    strokeWidth + 10.dp.toPx()
                ),
                size = androidx.compose.ui.geometry.Size(
                    size.width - 2 * (strokeWidth + 10.dp.toPx()),
                    size.height - 2 * (strokeWidth + 10.dp.toPx())
                ),
                style = Stroke(width = innerStrokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "GEI Score",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$geiScore%",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = solarColor
            )
        }
    }
}
