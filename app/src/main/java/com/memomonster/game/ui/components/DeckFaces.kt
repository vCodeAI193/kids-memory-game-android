package com.memomonster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.ui.theme.MonsterColors
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Kartenmotive der Lern-Decks. Beide Karten eines Paares zeigen dieselbe Sache
 * auf zwei Arten – das ist der Lerneffekt:
 * - Zahlen-Deck: Ziffer ↔ ebenso viele Punkte
 * - Formen-Deck: gefüllte Form ↔ Umriss derselben Form
 */

/** Ziffer oder Punktemenge – je nach [variant]. */
@Composable
fun NumberFace(number: Int, variant: Int, modifier: Modifier = Modifier) {
    val color = MonsterColors[number.mod(MonsterColors.size)]
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (variant == 0) {
            Text(
                text = number.toString(),
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = color,
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                drawDotCount(number, color)
            }
        }
    }
}

/** Gefüllte Form oder Umriss derselben Form – je nach [variant]. */
@Composable
fun ShapeFace(shapeIndex: Int, variant: Int, modifier: Modifier = Modifier) {
    val color = MonsterColors[shapeIndex.mod(MonsterColors.size)]
    Canvas(modifier = modifier) {
        drawDeckShape(shapeIndex, color, filled = variant == 0)
    }
}

/**
 * Zeichnet [count] Punkte in einem möglichst quadratischen Raster – so lässt
 * sich die Menge auf einen Blick erfassen.
 */
private fun DrawScope.drawDotCount(count: Int, color: Color) {
    if (count <= 0) return
    val columns = ceil(sqrt(count.toFloat())).toInt().coerceAtLeast(1)
    val rows = ceil(count.toFloat() / columns).toInt().coerceAtLeast(1)
    val cellW = size.width / columns
    val cellH = size.height / rows
    val radius = minOf(cellW, cellH) * 0.32f
    repeat(count) { index ->
        val row = index / columns
        val column = index % columns
        // Die letzte Reihe wird zentriert, damit nichts schief wirkt.
        val itemsInRow = if (row == rows - 1) count - row * columns else columns
        val rowOffset = (columns - itemsInRow) * cellW / 2f
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(
                x = rowOffset + cellW * (column + 0.5f),
                y = cellH * (row + 0.5f),
            ),
        )
    }
}

/**
 * Formentabelle: Vielecke und Sterne wechseln sich ab, damit schon die ersten
 * Formen eines Decks möglichst unterschiedlich aussehen.
 * `first` = Ecken bzw. Zacken, `second` = Stern statt Vieleck.
 */
private val DECK_SHAPES: List<Pair<Int, Boolean>> = listOf(
    3 to false, 4 to false, 5 to true, 5 to false, 6 to false,
    6 to true, 8 to false, 8 to true, 7 to false, 7 to true,
    10 to false, 10 to true, 9 to false, 9 to true, 11 to true,
)

/** Zeichnet die Form mit dem Index [shapeIndex] – gefüllt oder als Umriss. */
fun DrawScope.drawDeckShape(shapeIndex: Int, color: Color, filled: Boolean) {
    val (corners, isStar) = DECK_SHAPES[shapeIndex.mod(DECK_SHAPES.size)]
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.34f
    val path = if (isStar) {
        starPath(center, radius, corners)
    } else {
        polygonPath(center, radius, corners)
    }
    if (filled) {
        drawPath(path, color)
    } else {
        drawPath(path, color, style = Stroke(width = size.minDimension * 0.09f))
    }
}

private fun polygonPath(center: Offset, radius: Float, corners: Int): Path {
    val path = Path()
    repeat(corners) { i ->
        // Start oben, dann im Uhrzeigersinn.
        val angle = -PI / 2 + 2.0 * PI * i / corners
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun starPath(center: Offset, radius: Float, points: Int): Path {
    val path = Path()
    repeat(points * 2) { i ->
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = -PI / 2 + PI * i / points
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
