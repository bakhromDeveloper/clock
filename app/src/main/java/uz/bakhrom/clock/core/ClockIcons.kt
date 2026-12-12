package uz.bakhrom.clock.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Ilovada ishlatiladigan ikonkalar.
 *
 * `androidx.compose.material:material-icons-*` kutubxonasi loyihaga qo'shilmagan
 * (u Compose'ning yangi versiyalarida eskirgan), shuning uchun kerakli ikonkalar
 * shu yerda 24x24 vektor sifatida chizilgan.
 */
private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun ImageVector.Builder.fill(
    fillType: PathFillType = PathFillType.NonZero,
    block: PathBuilder.() -> Unit,
) = path(
    fill = SolidColor(Color.Black),
    pathFillType = fillType,
    pathBuilder = block,
)

private fun ImageVector.Builder.line(
    width: Float = 1.9f,
    block: PathBuilder.() -> Unit,
) = path(
    stroke = SolidColor(Color.Black),
    strokeLineWidth = width,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
    pathBuilder = block,
)

/** Markazi (cx, cy) bo'lgan aylana konturi. */
private fun PathBuilder.circleOutline(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, true, true, cx + r, cy)
    arcTo(r, r, 0f, true, true, cx - r, cy)
}

// --- Umumiy boshqaruv ikonkalari ---------------------------------------------

val ClockIcons_Add: ImageVector by lazy {
    icon("Add") {
        fill {
            moveTo(19f, 13f); horizontalLineTo(13f); verticalLineTo(19f); horizontalLineTo(11f)
            verticalLineTo(13f); horizontalLineTo(5f); verticalLineTo(11f); horizontalLineTo(11f)
            verticalLineTo(5f); horizontalLineTo(13f); verticalLineTo(11f); horizontalLineTo(19f)
            close()
        }
    }
}

val ClockIcons_Close: ImageVector by lazy {
    icon("Close") {
        fill {
            moveTo(19f, 6.41f); lineTo(17.59f, 5f); lineTo(12f, 10.59f); lineTo(6.41f, 5f)
            lineTo(5f, 6.41f); lineTo(10.59f, 12f); lineTo(5f, 17.59f); lineTo(6.41f, 19f)
            lineTo(12f, 13.41f); lineTo(17.59f, 19f); lineTo(19f, 17.59f); lineTo(13.41f, 12f)
            close()
        }
    }
}

val ClockIcons_Check: ImageVector by lazy {
    icon("Check") {
        fill {
            moveTo(9f, 16.17f); lineTo(4.83f, 12f); lineTo(3.41f, 13.41f); lineTo(9f, 19f)
            lineTo(21f, 7f); lineTo(19.59f, 5.59f)
            close()
        }
    }
}

val ClockIcons_Delete: ImageVector by lazy {
    icon("Delete") {
        fill {
            moveTo(6f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 4f)
            horizontalLineToRelative(-3.5f)
            lineToRelative(-1f, -1f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineTo(4f)
            close()
        }
    }
}

val ClockIcons_Search: ImageVector by lazy {
    icon("Search") {
        line(width = 2f) { circleOutline(10.5f, 10.5f, 6.5f) }
        line(width = 2.2f) {
            moveTo(15.4f, 15.4f)
            lineTo(20f, 20f)
        }
    }
}

val ClockIcons_Play: ImageVector by lazy {
    icon("Play") {
        fill {
            moveTo(8f, 5f); verticalLineTo(19f); lineTo(19f, 12f)
            close()
        }
    }
}

val ClockIcons_Pause: ImageVector by lazy {
    icon("Pause") {
        fill {
            moveTo(6f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6f); close()
            moveTo(14f, 5f); horizontalLineTo(18f); verticalLineTo(19f); horizontalLineTo(14f); close()
        }
    }
}

val ClockIcons_Stop: ImageVector by lazy {
    icon("Stop") {
        fill {
            moveTo(6f, 6f); horizontalLineTo(18f); verticalLineTo(18f); horizontalLineTo(6f); close()
        }
    }
}

val ClockIcons_Refresh: ImageVector by lazy {
    icon("Refresh") {
        fill {
            moveTo(17.65f, 6.35f)
            curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
            curveToRelative(-4.42f, 0f, -8f, 3.58f, -8f, 8f)
            reflectiveCurveToRelative(3.58f, 8f, 8f, 8f)
            curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
            horizontalLineToRelative(-2.08f)
            curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
            lineTo(13f, 11f)
            horizontalLineToRelative(7f)
            verticalLineTo(4f)
            close()
        }
    }
}

val ClockIcons_Flag: ImageVector by lazy {
    icon("Flag") {
        fill {
            moveTo(5f, 3f); horizontalLineTo(7f); verticalLineTo(21f); horizontalLineTo(5f); close()
            moveTo(8f, 4f); lineTo(19f, 4f); lineTo(16.5f, 8.5f); lineTo(19f, 13f)
            lineTo(8f, 13f); close()
        }
    }
}

// --- Bo'limlar ikonkalari -----------------------------------------------------

val ClockIcons_Alarm: ImageVector by lazy {
    icon("Alarm") {
        line { circleOutline(12f, 13f, 7.6f) }
        line {
            moveTo(12f, 8.6f); lineTo(12f, 13f); lineTo(15.4f, 13f)
        }
        line(width = 2.1f) {
            moveTo(4.4f, 6.2f); lineTo(7.6f, 3.4f)
            moveTo(19.6f, 6.2f); lineTo(16.4f, 3.4f)
        }
    }
}

val ClockIcons_Globe: ImageVector by lazy {
    icon("Globe") {
        line { circleOutline(12f, 12f, 9f) }
        line {
            moveTo(12f, 3f)
            arcTo(4f, 9f, 0f, true, true, 12f, 21f)
            arcTo(4f, 9f, 0f, true, true, 12f, 3f)
        }
        line(width = 1.6f) {
            moveTo(3.2f, 12f); lineTo(20.8f, 12f)
            moveTo(4.6f, 7.4f); lineTo(19.4f, 7.4f)
            moveTo(4.6f, 16.6f); lineTo(19.4f, 16.6f)
        }
    }
}

val ClockIcons_Stopwatch: ImageVector by lazy {
    icon("Stopwatch") {
        fill {
            moveTo(9.5f, 1.4f); horizontalLineTo(14.5f); verticalLineTo(3.4f)
            horizontalLineTo(9.5f); close()
        }
        line { circleOutline(12f, 13.4f, 7.6f) }
        line {
            moveTo(12f, 13.4f); lineTo(12f, 8.6f)
        }
        line(width = 2.1f) {
            moveTo(18.2f, 6.4f); lineTo(20.2f, 4.4f)
        }
    }
}

val ClockIcons_Hourglass: ImageVector by lazy {
    icon("Hourglass") {
        fill {
            moveTo(6f, 2f)
            verticalLineTo(8f)
            lineTo(10f, 12f)
            lineTo(6f, 16f)
            verticalLineTo(22f)
            horizontalLineTo(18f)
            verticalLineTo(16f)
            lineTo(14f, 12f)
            lineTo(18f, 8f)
            verticalLineTo(2f)
            close()
        }
    }
}
