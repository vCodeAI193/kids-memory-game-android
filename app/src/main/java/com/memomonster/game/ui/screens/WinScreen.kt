package com.memomonster.game.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.theme.MonsterColors
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

/**
 * Gewinnbildschirm: Konfettiregen, jubelnde Monster und ein großer
 * "Nochmal spielen"-Button. Zusätzlich ein Home-Button.
 */
@Composable
fun WinScreen(
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CelebratingMonsters()

            Spacer(Modifier.height(24.dp))

            StarRow()

            Spacer(Modifier.height(48.dp))

            // Nochmal-Spielen-Button (kreisförmiger Neustart-Pfeil).
            ReplayButton(onClick = onPlayAgain)

            Spacer(Modifier.height(24.dp))

            // Home-Button
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[5])
                    .clickable { onHome() },
                contentAlignment = Alignment.Center,
            ) {
                HomeGlyph()
            }
        }

        // Konfetti liegt über allem und ignoriert Klicks.
        KonfettiView(
            modifier = Modifier.fillMaxSize(),
            parties = celebrationParties(),
        )
    }
}

private fun celebrationParties(): List<Party> {
    val colors = listOf(
        0xFFF44336.toInt(),
        0xFF2196F3.toInt(),
        0xFFFFC107.toInt(),
        0xFF4CAF50.toInt(),
        0xFFFF7043.toInt(),
        0xFF7C4DFF.toInt(),
    )
    val emitter = Emitter(duration = 3, timeUnit = TimeUnit.SECONDS).perSecond(120)
    return listOf(
        Party(
            speed = 10f,
            maxSpeed = 40f,
            damping = 0.9f,
            angle = 270,
            spread = 90,
            colors = colors,
            emitter = emitter,
            position = Position.Relative(0.5, 0.0),
        ),
    )
}

@Composable
private fun CelebratingMonsters() {
    val transition = rememberInfiniteTransition(label = "cheer")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        listOf(2, 5, 8).forEachIndexed { index, monsterId ->
            val jump by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(500, delayMillis = index * 120),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "jump$index",
            )
            MonsterFace(
                monsterId = monsterId,
                modifier = Modifier
                    .size(96.dp)
                    .scale(1f + jump * 0.1f),
            )
        }
    }
}

@Composable
private fun StarRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) { i ->
            StarShape(
                color = MonsterColors[2],
                modifier = Modifier.size(if (i == 1) 64.dp else 48.dp),
            )
        }
    }
}

@Composable
private fun StarShape(color: Color, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.minDimension / 2f
        val inner = outer * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val angle = Math.PI / 2 * -1 + i * Math.PI / 5
            val x = cx + (r * Math.cos(angle)).toFloat()
            val y = cy + (r * Math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}

@Composable
private fun ReplayButton(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "replayPulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(4000)),
        label = "spin",
    )

    Box(
        modifier = Modifier
            .scale(pulse)
            .size(130.dp)
            .clip(CircleShape)
            .background(MonsterColors[3])
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        ReplayGlyph(modifier = Modifier.size(64.dp).rotate(spin))
    }
}

@Composable
private fun ReplayGlyph(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.12f
        val r = size.minDimension * 0.32f
        val cx = size.width / 2f
        val cy = size.height / 2f
        // offener Kreis (Neustart-Pfeil)
        drawArc(
            color = Color.White,
            startAngle = 40f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(cx - r, cy - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
        )
        // Pfeilspitze
        val ax = cx + r
        val ay = cy
        val arrow = Path().apply {
            moveTo(ax, ay - stroke * 1.6f)
            lineTo(ax + stroke * 1.8f, ay)
            lineTo(ax, ay + stroke * 1.6f)
            close()
        }
        drawPath(arrow, Color.White)
    }
}

@Composable
private fun HomeGlyph() {
    Canvas(modifier = Modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.95f, h * 0.5f)
            lineTo(w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(roof, Color.White)
        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.5f),
            size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.4f),
        )
    }
}
