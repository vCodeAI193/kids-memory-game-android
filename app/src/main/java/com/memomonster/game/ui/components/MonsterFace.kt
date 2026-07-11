package com.memomonster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.memomonster.game.ui.theme.MonsterColors
import kotlin.math.min

/**
 * Zeichnet ein buntes Monster rein prozedural (ohne Bild-Assets).
 * Aus [monsterId] werden Farbe, Augenzahl, Horn- und Mundform abgeleitet,
 * sodass jedes Motiv eindeutig unterscheidbar ist.
 */
@Composable
fun MonsterFace(
    monsterId: Int,
    modifier: Modifier = Modifier,
) {
    val color = MonsterColors[monsterId % MonsterColors.size]
    val variant = monsterId % 5
    val eyeCount = if (monsterId % 3 == 0) 3 else 2

    Canvas(modifier = modifier) {
        drawMonster(color = color, variant = variant, eyeCount = eyeCount)
    }
}

private fun DrawScope.drawMonster(color: Color, variant: Int, eyeCount: Int) {
    val s = min(size.width, size.height)
    val cx = size.width / 2f
    val cy = size.height / 2f

    val bodyW = s * 0.62f
    val bodyH = s * 0.62f
    val bodyTop = cy - bodyH / 2f
    val bodyLeft = cx - bodyW / 2f

    val dark = color.copy(alpha = 1f).darken(0.18f)

    // Hörner / Antennen je nach Variante
    when (variant) {
        0, 3 -> {
            // Zwei spitze Hörner
            drawHorn(cx - bodyW * 0.30f, bodyTop, s * 0.14f, dark, tiltLeft = true)
            drawHorn(cx + bodyW * 0.30f, bodyTop, s * 0.14f, dark, tiltLeft = false)
        }
        1 -> {
            // Zwei Antennen mit Kugel
            drawCircle(dark, radius = s * 0.05f, center = Offset(cx - bodyW * 0.22f, bodyTop - s * 0.10f))
            drawCircle(dark, radius = s * 0.05f, center = Offset(cx + bodyW * 0.22f, bodyTop - s * 0.10f))
        }
        else -> {
            // Zacken-Kamm oben
            val crest = Path().apply {
                moveTo(cx - bodyW * 0.35f, bodyTop + s * 0.02f)
                repeat(4) { i ->
                    val x = cx - bodyW * 0.35f + bodyW * 0.70f * (i / 3f)
                    lineTo(x + bodyW * 0.10f, bodyTop - s * 0.10f)
                    lineTo(x + bodyW * 0.20f, bodyTop + s * 0.02f)
                }
                close()
            }
            drawPath(crest, dark)
        }
    }

    // Runder Körper
    drawRoundBody(bodyLeft, bodyTop, bodyW, bodyH, color)

    // Bäuchlein-Highlight
    drawCircle(
        color = color.lighten(0.15f),
        radius = bodyW * 0.20f,
        center = Offset(cx, cy + bodyH * 0.18f),
    )

    // Augen
    val eyeY = cy - bodyH * 0.08f
    val eyeR = s * 0.09f
    val pupilR = s * 0.045f
    val eyeSpread = bodyW * 0.22f
    val eyeXs = when (eyeCount) {
        3 -> listOf(cx - eyeSpread, cx, cx + eyeSpread)
        else -> listOf(cx - eyeSpread * 0.7f, cx + eyeSpread * 0.7f)
    }
    eyeXs.forEach { ex ->
        drawCircle(Color.White, radius = eyeR, center = Offset(ex, eyeY))
        drawCircle(Color(0xFF222222), radius = pupilR, center = Offset(ex, eyeY + eyeR * 0.15f))
        drawCircle(Color.White, radius = pupilR * 0.35f, center = Offset(ex + pupilR * 0.3f, eyeY - eyeR * 0.05f))
    }

    // Mund je nach Variante
    val mouthY = cy + bodyH * 0.18f
    when (variant) {
        0 -> {
            // Breites Lächeln mit Zähnen
            val mouth = Path().apply {
                moveTo(cx - bodyW * 0.18f, mouthY)
                quadraticBezierTo(cx, mouthY + bodyH * 0.16f, cx + bodyW * 0.18f, mouthY)
                close()
            }
            drawPath(mouth, Color(0xFF5D2B2B))
            // Zahn
            drawRect(
                color = Color.White,
                topLeft = Offset(cx - s * 0.03f, mouthY),
                size = Size(s * 0.06f, s * 0.05f),
            )
        }
        1 -> {
            // Kleiner runder Mund (Überraschung)
            drawCircle(Color(0xFF5D2B2B), radius = s * 0.06f, center = Offset(cx, mouthY + s * 0.02f))
        }
        else -> {
            // Zufriedenes Grinsen
            val grin = Path().apply {
                moveTo(cx - bodyW * 0.16f, mouthY)
                quadraticBezierTo(cx, mouthY + bodyH * 0.12f, cx + bodyW * 0.16f, mouthY)
            }
            drawPath(
                path = grin,
                color = Color(0xFF5D2B2B),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = s * 0.03f),
            )
        }
    }

    // Wangen
    drawCircle(Color(0x33FF5252), radius = s * 0.05f, center = Offset(cx - bodyW * 0.30f, mouthY))
    drawCircle(Color(0x33FF5252), radius = s * 0.05f, center = Offset(cx + bodyW * 0.30f, mouthY))
}

private fun DrawScope.drawRoundBody(left: Float, top: Float, w: Float, h: Float, color: Color) {
    // Körper als abgerundetes Rechteck mit sehr großem Radius (fast oval).
    drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.45f, h * 0.45f),
    )
}

private fun DrawScope.drawHorn(x: Float, baseY: Float, height: Float, color: Color, tiltLeft: Boolean) {
    val dir = if (tiltLeft) -1f else 1f
    val path = Path().apply {
        moveTo(x - height * 0.4f, baseY + height * 0.3f)
        lineTo(x + dir * height * 0.4f, baseY - height)
        lineTo(x + height * 0.4f, baseY + height * 0.3f)
        close()
    }
    drawPath(path, color)
}

private fun Color.darken(amount: Float): Color = Color(
    red = (red * (1 - amount)).coerceIn(0f, 1f),
    green = (green * (1 - amount)).coerceIn(0f, 1f),
    blue = (blue * (1 - amount)).coerceIn(0f, 1f),
    alpha = alpha,
)

private fun Color.lighten(amount: Float): Color = Color(
    red = (red + (1 - red) * amount).coerceIn(0f, 1f),
    green = (green + (1 - green) * amount).coerceIn(0f, 1f),
    blue = (blue + (1 - blue) * amount).coerceIn(0f, 1f),
    alpha = alpha,
)
