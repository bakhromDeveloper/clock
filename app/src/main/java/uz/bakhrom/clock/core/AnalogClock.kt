package uz.bakhrom.clock.core

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Oddiy analog soat ciferblati. */
@Composable
fun AnalogClock(
    millis: Long,
    zone: TimeZone,
    modifier: Modifier = Modifier,
    dialColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    handColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val c = Calendar.getInstance(zone)
    c.timeInMillis = millis
    val hour = c.get(Calendar.HOUR).toFloat()
    val minute = c.get(Calendar.MINUTE).toFloat()
    val second = c.get(Calendar.SECOND).toFloat()

    Canvas(modifier) {
        val radius = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = dialColor, radius = radius, center = center)
        drawCircle(
            color = accentColor.copy(alpha = 0.25f),
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.03f),
        )

        // Soat belgilari
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30).toDouble())
            val outer = radius * 0.88f
            val inner = if (i % 3 == 0) radius * 0.72f else radius * 0.80f
            val width = if (i % 3 == 0) radius * 0.045f else radius * 0.02f
            drawLine(
                color = handColor.copy(alpha = 0.6f),
                start = center + Offset(
                    (sin(angle) * inner).toFloat(),
                    (-cos(angle) * inner).toFloat(),
                ),
                end = center + Offset(
                    (sin(angle) * outer).toFloat(),
                    (-cos(angle) * outer).toFloat(),
                ),
                strokeWidth = width,
                cap = StrokeCap.Round,
            )
        }

        fun hand(fraction: Float, length: Float, width: Float, color: Color) {
            val angle = Math.toRadians((fraction * 360f).toDouble())
            drawLine(
                color = color,
                start = center - Offset(
                    (sin(angle) * radius * 0.12f).toFloat(),
                    (-cos(angle) * radius * 0.12f).toFloat(),
                ),
                end = center + Offset(
                    (sin(angle) * radius * length).toFloat(),
                    (-cos(angle) * radius * length).toFloat(),
                ),
                strokeWidth = radius * width,
                cap = StrokeCap.Round,
            )
        }

        hand((hour + minute / 60f) / 12f, 0.50f, 0.055f, handColor)
        hand((minute + second / 60f) / 60f, 0.72f, 0.038f, handColor)
        hand(second / 60f, 0.78f, 0.016f, accentColor)

        drawCircle(color = accentColor, radius = radius * 0.045f, center = center)
    }
}
