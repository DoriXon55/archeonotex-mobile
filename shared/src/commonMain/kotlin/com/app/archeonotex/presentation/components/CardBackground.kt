package com.app.archeonotex.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin


@Composable
fun CardBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
    lineCount: Int = 12
) {
    Canvas(modifier = modifier){
        val stroke = Stroke(width = 1.dp.toPx())
        val step = 6.dp.toPx()
        val amp1 = size.height * 0.047f
        val amp2 = size.height * 0.021f

        repeat(lineCount){i ->
            val baseY = size.height * (i + 0.5f) / lineCount
            val path = Path()
            var x = 0f

            while (x <= size.width + step)
            {
                val t = x / size.width * 2f * PI.toFloat()
                val y = baseY + amp1 * sin(t + i * 0.30f) + amp2 * sin(t * 2.3f + i * 0.55f + 1f)
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x,y)
                x += step
            }
            drawPath(path, color = lineColor, style = stroke)
        }
    }
}