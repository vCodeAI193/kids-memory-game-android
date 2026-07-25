package com.memomonster.game.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import com.memomonster.game.model.ACCESSORY_CROWN
import com.memomonster.game.model.ACCESSORY_GLASSES
import com.memomonster.game.model.ACCESSORY_HAT
import com.memomonster.game.model.ACCESSORY_NONE
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MonsterColors
import kotlin.math.min

/**
 * Zeichnet ein buntes Monster rein prozedural (ohne Bild-Assets).
 * Aus [monsterId] werden Farbe, Körperform, Augenzahl, Horn- und Mundform
 * abgeleitet (siehe [MonsterSpec.fromId]), sodass jedes der 16 Motive eindeutig
 * unterscheidbar ist: Farben wiederholen sich erst ab ID 10, und Paare mit
 * gleicher Farbe (ID und ID+10) haben immer unterschiedliche Körperformen.
 * Mit [blinking] blinzelt das Monster gelegentlich (lebendiger Idle-Effekt).
 */
@Composable
fun MonsterFace(
    monsterId: Int,
    modifier: Modifier = Modifier,
    blinking: Boolean = false,
    sleeping: Boolean = false,
    accessory: Int = ACCESSORY_NONE,
) {
    MonsterFace(
        spec = MonsterSpec.fromId(monsterId),
        modifier = modifier,
        blinking = blinking,
        sleeping = sleeping,
        accessory = accessory,
    )
}

/** Zeichnet ein Monster aus einer freien [MonsterSpec] (Monster-Werkstatt). */
@Composable
fun MonsterFace(
    spec: MonsterSpec,
    modifier: Modifier = Modifier,
    blinking: Boolean = false,
    sleeping: Boolean = false,
    accessory: Int = ACCESSORY_NONE,
) {
    val color = MonsterColors[spec.colorIndex.mod(MonsterColors.size)]

    // Gelegentliches Blinzeln: Augen sind fast immer offen (1f) und schließen
    // sich kurz. Der Seed versetzt die Monster gegeneinander, damit nicht
    // alle gleichzeitig blinzeln.
    // Bei reduzierter Bewegung blinzelt niemand – die Augen bleiben ruhig offen.
    val reducedMotion = LocalReducedMotion.current

    val eyeOpenness = if (sleeping) {
        // Schlafendes Monster: Augen bleiben geschlossen.
        0.08f
    } else if (blinking && !reducedMotion) {
        val seedDelay = (spec.colorIndex * 7 + spec.variant * 13) % 900
        val transition = rememberInfiniteTransition(label = "blink")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 3400 + seedDelay
                    1f at 0
                    1f at 2700 + seedDelay
                    0.08f at 2820 + seedDelay
                    1f at 2960 + seedDelay
                },
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
            ),
            label = "eyeOpenness",
        )
        value
    } else {
        1f
    }

    Canvas(modifier = modifier) {
        drawMonster(
            color = color,
            variant = spec.variant.mod(5),
            eyeCount = spec.eyeCount.coerceIn(2, 3),
            bodyShape = spec.bodyShape.mod(3),
            eyeOpenness = eyeOpenness,
            accessory = accessory,
        )
    }
}

private fun DrawScope.drawMonster(
    color: Color,
    variant: Int,
    eyeCount: Int,
    bodyShape: Int,
    eyeOpenness: Float = 1f,
    accessory: Int = ACCESSORY_NONE,
) {
    val s = min(size.width, size.height)
    val cx = size.width / 2f
    val cy = size.height / 2f

    // Körperform: 0 = rund, 1 = eckig, 2 = hochovaler Körper
    val bodyW = if (bodyShape == 2) s * 0.54f else s * 0.62f
    val bodyH = if (bodyShape == 2) s * 0.72f else s * 0.62f
    val cornerFactor = when (bodyShape) {
        1 -> 0.18f
        2 -> 0.50f
        else -> 0.45f
    }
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

    // Körper (Form je nach bodyShape)
    drawRoundBody(bodyLeft, bodyTop, bodyW, bodyH, color, cornerFactor)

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
        // Blinzeln: Auge vertikal um den Augenmittelpunkt zusammenstauchen.
        scale(scaleX = 1f, scaleY = eyeOpenness.coerceIn(0.05f, 1f), pivot = Offset(ex, eyeY)) {
            drawCircle(Color.White, radius = eyeR, center = Offset(ex, eyeY))
            drawCircle(Color(0xFF222222), radius = pupilR, center = Offset(ex, eyeY + eyeR * 0.15f))
            drawCircle(Color.White, radius = pupilR * 0.35f, center = Offset(ex + pupilR * 0.3f, eyeY - eyeR * 0.05f))
        }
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

    // Verdientes Accessoire (Brille, Hut, Krone) ganz zum Schluss darüber.
    drawAccessory(accessory, cx, cy, s, bodyW, bodyH, eyeY, eyeSpread, eyeCount)
}

/**
 * Zeichnet das durch häufiges Finden verdiente Accessoire: Brille auf den
 * Augen, Hut oder Krone über dem Kopf.
 */
private fun DrawScope.drawAccessory(
    accessory: Int,
    cx: Float,
    cy: Float,
    s: Float,
    bodyW: Float,
    bodyH: Float,
    eyeY: Float,
    eyeSpread: Float,
    eyeCount: Int,
) {
    val bodyTop = cy - bodyH / 2f
    when (accessory) {
        ACCESSORY_GLASSES -> {
            val frame = Color(0xCC263238)
            val r = s * 0.11f
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = s * 0.022f)
            val spread = if (eyeCount == 3) eyeSpread else eyeSpread * 0.7f
            drawCircle(frame, radius = r, center = Offset(cx - spread, eyeY), style = stroke)
            drawCircle(frame, radius = r, center = Offset(cx + spread, eyeY), style = stroke)
            drawLine(
                color = frame,
                start = Offset(cx - spread + r, eyeY),
                end = Offset(cx + spread - r, eyeY),
                strokeWidth = s * 0.022f,
            )
        }
        ACCESSORY_HAT -> {
            val hat = Color(0xFF3949AB)
            // Krempe und Zylinder
            drawRoundRect(
                color = hat,
                topLeft = Offset(cx - bodyW * 0.42f, bodyTop - s * 0.04f),
                size = Size(bodyW * 0.84f, s * 0.05f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.025f, s * 0.025f),
            )
            drawRoundRect(
                color = hat,
                topLeft = Offset(cx - bodyW * 0.24f, bodyTop - s * 0.20f),
                size = Size(bodyW * 0.48f, s * 0.17f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.02f, s * 0.02f),
            )
        }
        ACCESSORY_CROWN -> {
            val gold = Color(0xFFFFC107)
            val baseY = bodyTop - s * 0.03f
            val topY = bodyTop - s * 0.20f
            val left = cx - bodyW * 0.30f
            val right = cx + bodyW * 0.30f
            val crown = Path().apply {
                moveTo(left, baseY)
                lineTo(left, topY + s * 0.06f)
                lineTo(left + (right - left) * 0.25f, topY + s * 0.13f)
                lineTo(cx, topY)
                lineTo(right - (right - left) * 0.25f, topY + s * 0.13f)
                lineTo(right, topY + s * 0.06f)
                lineTo(right, baseY)
                close()
            }
            drawPath(crown, gold)
        }
    }
}

private fun DrawScope.drawRoundBody(
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    color: Color,
    cornerFactor: Float,
) {
    // Körper als abgerundetes Rechteck; der Radius bestimmt die Form
    // (klein = eckig, groß = fast oval).
    drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * cornerFactor, h * cornerFactor),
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
