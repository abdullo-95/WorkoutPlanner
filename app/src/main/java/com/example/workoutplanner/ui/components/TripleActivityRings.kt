package com.example.workoutplanner.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun TripleActivityRings(
    caloriesToday: Double,
    caloriesGoal: Double = 500.0,
    tonnageToday: Double,
    tonnageGoal: Double = 2000.0,
    waterLitersToday: Double,
    waterGoal: Double,
    modifier: Modifier = Modifier
) {
    val calProgress by animateFloatAsState(
        targetValue = (caloriesToday / caloriesGoal.coerceAtLeast(1.0)).toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(900),
        label = "calRing"
    )
    val tonProgress by animateFloatAsState(
        targetValue = (tonnageToday / tonnageGoal.coerceAtLeast(1.0)).toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(1050),
        label = "tonRing"
    )
    val waterProgress by animateFloatAsState(
        targetValue = (waterLitersToday / waterGoal.coerceAtLeast(1.0)).toFloat().coerceIn(0.05f, 1f),
        animationSpec = tween(1200),
        label = "waterRing"
    )

    val calColor = Color(0xFFFF5722)
    val tonColor = MaterialTheme.colorScheme.primary
    val waterColor = Color(0xFF00E5FF)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(120.dp)) {
                val strokeWidth = 11.dp.toPx()
                val gap = 4.dp.toPx()

                fun drawRing(inset: Float, color: Color, progress: Float) {
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = color.copy(alpha = 0.18f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                val step = strokeWidth + gap
                drawRing(strokeWidth / 2f, calColor, calProgress)
                drawRing(strokeWidth / 2f + step, tonColor, tonProgress)
                drawRing(strokeWidth / 2f + step * 2, waterColor, waterProgress)
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            RingStatRow("Калории", "${caloriesToday.toInt()} / ${caloriesGoal.toInt()} ккал", calColor)
            RingStatRow("Тоннаж", "${tonnageToday.toInt()} / ${tonnageGoal.toInt()} кг", tonColor)
            RingStatRow("Вода", "${String.format("%.1f", waterLitersToday)} / ${String.format("%.1f", waterGoal)} л", waterColor)
        }
    }
}

@Composable
private fun RingStatRow(label: String, value: String, color: Color) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
