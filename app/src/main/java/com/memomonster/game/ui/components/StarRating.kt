package com.memomonster.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.memomonster.game.ui.theme.MonsterYellow

/**
 * Zeichnet einen einzelnen Stern (gefüllt oder als grauer Umriss).
 */
@Composable
fun Star(
    filled: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MonsterYellow,
) {
    Canvas(modifier = modifier) {
        val path = starPath()
        if (filled) {
            drawPath(path, color)
        } else {
            drawPath(path, Color(0x33000000), style = Stroke(width = size.minDimension * 0.08f))
        }
    }
}

/**
 * Reihe aus [total] Sternen, davon [filled] gefüllt. Wird für Bestwerte und
 * die Gewinn-Bewertung wiederverwendet.
 */
@Composable
fun StarRow(
    filled: Int,
    total: Int = 3,
    starSize: Dp = 28.dp,
    spacing: Dp = 6.dp,
    color: Color = MonsterYellow,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { i ->
            Star(
                filled = i < filled,
                color = color,
                modifier = Modifier.size(starSize),
            )
        }
    }
}

private fun DrawScope.starPath(): Path {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.minDimension / 2f
    val inner = outer * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val angle = -Math.PI / 2 + i * Math.PI / 5
        val x = cx + (r * Math.cos(angle)).toFloat()
        val y = cy + (r * Math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
