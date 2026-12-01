package com.example.fitnesstracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.fitnesstracker.ui.theme.FitColors

// Лінійний графік ваги: сітка, лінія та точки. Значень має бути щонайменше два
@Composable
fun WeightChart(values: List<Double>, description: String, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(108.dp)
            .semantics { contentDescription = description }
    ) {
        listOf(20.dp, 60.dp, 100.dp).forEach { y ->
            drawLine(
                color = FitColors.Track,
                start = Offset(0f, y.toPx()),
                end = Offset(size.width, y.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }

        val min = values.min()
        val spread = values.max() - min
        val side = 10.dp.toPx()
        val top = 30.dp.toPx()
        val bottom = 94.dp.toPx()
        val step = (size.width - 2 * side) / (values.size - 1)
        val points = values.mapIndexed { index, value ->
            // Однакові значення малюємо рівною лінією посередині
            val ratio = if (spread == 0.0) 0.5 else (value - min) / spread
            Offset(side + step * index, bottom - (bottom - top) * ratio.toFloat())
        }

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = line,
            color = FitColors.Primary,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Коли точок багато (рік), проміжні кружечки лише заважають
        if (points.size <= 31) {
            points.dropLast(1).forEach { point ->
                drawCircle(Color.White, radius = 4.dp.toPx(), center = point)
                drawCircle(
                    color = FitColors.Primary,
                    radius = 4.dp.toPx(),
                    center = point,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        drawCircle(FitColors.Primary, radius = 6.dp.toPx(), center = points.last())
    }
}
