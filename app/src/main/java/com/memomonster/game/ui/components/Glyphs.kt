package com.memomonster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import com.memomonster.game.ui.theme.CreamBackground
import com.memomonster.game.ui.theme.TextDark

/**
 * Gemeinsame, prozedural gezeichnete Icons. Jedes Glyph nimmt einen [tint]
 * und einen [modifier] (Standardgröße 24 dp) – so gibt es jede Form nur einmal
 * im Projekt statt als Kopie in jedem Screen.
 */

@Composable
fun HomeGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.95f, h * 0.5f)
            lineTo(w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(roof, tint)
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.2f, h * 0.5f),
            size = Size(w * 0.6f, h * 0.4f),
        )
    }
}

@Composable
fun BackGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.14f
        val path = Path().apply {
            moveTo(size.width * 0.6f, size.height * 0.2f)
            lineTo(size.width * 0.3f, size.height * 0.5f)
            lineTo(size.width * 0.6f, size.height * 0.8f)
        }
        drawPath(path, tint, style = Stroke(width = stroke))
    }
}

@Composable
fun PlayGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.15f)
            lineTo(size.width * 0.25f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
            close()
        }
        drawPath(path, tint)
    }
}

@Composable
fun PauseGlyph(modifier: Modifier = Modifier.size(22.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barW = w * 0.28f
        drawRect(tint, topLeft = Offset(w * 0.14f, h * 0.1f), size = Size(barW, h * 0.8f))
        drawRect(tint, topLeft = Offset(w * 0.58f, h * 0.1f), size = Size(barW, h * 0.8f))
    }
}

@Composable
fun CheckGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.14f
        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.55f)
            lineTo(size.width * 0.42f, size.height * 0.75f)
            lineTo(size.width * 0.8f, size.height * 0.28f)
        }
        drawPath(path, tint, style = Stroke(width = stroke))
    }
}

@Composable
fun MagnifierGlyph(modifier: Modifier = Modifier.size(22.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.1f
        drawCircle(
            tint,
            radius = w * 0.28f,
            center = Offset(w * 0.42f, h * 0.42f),
            style = Stroke(width = stroke),
        )
        drawLine(tint, Offset(w * 0.63f, h * 0.63f), Offset(w * 0.9f, h * 0.9f), strokeWidth = stroke * 1.3f)
    }
}

@Composable
fun BoltGlyph(modifier: Modifier = Modifier.size(22.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bolt = Path().apply {
            moveTo(w * 0.6f, 0f)
            lineTo(w * 0.2f, h * 0.55f)
            lineTo(w * 0.45f, h * 0.55f)
            lineTo(w * 0.4f, h)
            lineTo(w * 0.8f, h * 0.4f)
            lineTo(w * 0.55f, h * 0.4f)
            close()
        }
        drawPath(bolt, tint)
    }
}

@Composable
fun NoteGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = TextDark) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawLine(tint, Offset(w * 0.62f, h * 0.12f), Offset(w * 0.62f, h * 0.72f), strokeWidth = w * 0.09f)
        val flag = Path().apply {
            moveTo(w * 0.62f, h * 0.12f)
            quadraticBezierTo(w * 0.95f, h * 0.22f, w * 0.70f, h * 0.42f)
            quadraticBezierTo(w * 0.82f, h * 0.26f, w * 0.62f, h * 0.24f)
            close()
        }
        drawPath(flag, tint)
        drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.47f, h * 0.76f))
    }
}

@Composable
fun PencilGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.62f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.38f)
            lineTo(w * 0.42f, h * 0.82f)
            lineTo(w * 0.18f, h * 0.58f)
            close()
        }
        drawPath(body, tint)
        val tip = Path().apply {
            moveTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.42f, h * 0.82f)
            lineTo(w * 0.1f, h * 0.9f)
            close()
        }
        drawPath(tip, Color(0xFFFFE082))
    }
}

@Composable
fun GearGlyph(
    modifier: Modifier = Modifier.size(28.dp),
    tint: Color = TextDark,
    holeColor: Color = CreamBackground,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.minDimension * 0.42f
        val inner = size.minDimension * 0.20f
        for (i in 0 until 8) {
            val angle = i * Math.PI / 4
            val x = cx + (outer * Math.cos(angle)).toFloat()
            val y = cy + (outer * Math.sin(angle)).toFloat()
            drawCircle(tint, radius = size.minDimension * 0.09f, center = Offset(x, y))
        }
        drawCircle(tint, radius = outer * 0.8f, center = Offset(cx, cy))
        drawCircle(holeColor, radius = inner, center = Offset(cx, cy))
    }
}

@Composable
fun TrophyGlyph(modifier: Modifier = Modifier.size(28.dp), tint: Color = Color(0xFFFFC107)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cup = Path().apply {
            moveTo(w * 0.25f, h * 0.12f)
            lineTo(w * 0.75f, h * 0.12f)
            lineTo(w * 0.68f, h * 0.55f)
            quadraticBezierTo(w * 0.5f, h * 0.68f, w * 0.32f, h * 0.55f)
            close()
        }
        drawPath(cup, tint)
        val stroke = w * 0.07f
        drawArc(
            color = tint,
            startAngle = -90f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(w * 0.70f, h * 0.14f),
            size = Size(w * 0.22f, h * 0.30f),
            style = Stroke(width = stroke),
        )
        drawArc(
            color = tint,
            startAngle = 90f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(w * 0.08f, h * 0.14f),
            size = Size(w * 0.22f, h * 0.30f),
            style = Stroke(width = stroke),
        )
        drawRect(tint, topLeft = Offset(w * 0.44f, h * 0.62f), size = Size(w * 0.12f, h * 0.16f))
        drawRect(tint, topLeft = Offset(w * 0.3f, h * 0.78f), size = Size(w * 0.4f, h * 0.10f))
    }
}

/** Wirbel: eine Spirale – mischt alle verdeckten Karten neu durch. */
@Composable
fun SwirlGlyph(modifier: Modifier = Modifier.size(24.dp), tint: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        // Spirale aus drei enger werdenden Bögen.
        val spiral = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            cubicTo(w * 0.98f, h * 0.12f, w * 0.96f, h * 0.86f, w * 0.42f, h * 0.84f)
            cubicTo(w * 0.10f, h * 0.82f, w * 0.14f, h * 0.34f, w * 0.52f, h * 0.36f)
            cubicTo(w * 0.74f, h * 0.38f, w * 0.72f, h * 0.64f, w * 0.50f, h * 0.62f)
        }
        drawPath(spiral, tint, style = Stroke(width = stroke))
    }
}

/** Herz – Markierung des Lieblingsmonsters im Sammelalbum. */
@Composable
fun HeartGlyph(
    modifier: Modifier = Modifier.size(24.dp),
    tint: Color = Color(0xFFE53935),
    filled: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val heart = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            cubicTo(w * -0.08f, h * 0.52f, w * 0.16f, h * 0.06f, w * 0.5f, h * 0.32f)
            cubicTo(w * 0.84f, h * 0.06f, w * 1.08f, h * 0.52f, w * 0.5f, h * 0.88f)
            close()
        }
        if (filled) {
            drawPath(heart, tint)
        } else {
            drawPath(heart, tint, style = Stroke(width = w * 0.12f))
        }
    }
}

/** Infinity-Zeichen für den Endlos-Modus. */
@Composable
fun InfinityGlyph(modifier: Modifier = Modifier.size(30.dp), tint: Color = TextDark) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.10f
        val loop = Path().apply {
            moveTo(w * 0.5f, h * 0.5f)
            cubicTo(w * 0.30f, h * 0.14f, w * 0.02f, h * 0.28f, w * 0.10f, h * 0.5f)
            cubicTo(w * 0.18f, h * 0.72f, w * 0.38f, h * 0.66f, w * 0.5f, h * 0.5f)
            cubicTo(w * 0.62f, h * 0.34f, w * 0.82f, h * 0.28f, w * 0.90f, h * 0.5f)
            cubicTo(w * 0.98f, h * 0.72f, w * 0.70f, h * 0.86f, w * 0.5f, h * 0.5f)
        }
        drawPath(loop, tint, style = Stroke(width = stroke))
    }
}
