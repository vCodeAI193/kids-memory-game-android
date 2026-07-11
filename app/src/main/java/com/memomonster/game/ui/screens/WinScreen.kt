package com.memomonster.game.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.PlayerPill
import com.memomonster.game.ui.components.Star
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.MonsterYellow
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

/**
 * Gewinnbildschirm: Konfettiregen, jubelnde Monster, im 1-Spieler-Modus
 * Sternebewertung + Kennzahlen (Züge/Zeit) + optionaler „Neuer Rekord"-Hinweis,
 * im 2-Spieler-Modus der Endstand mit Sieger-Hervorhebung. Neu freigeschaltete
 * Monster werden angezeigt. Dazu „Nochmal spielen"- und Home-Button.
 */
@Composable
fun WinScreen(
    stars: Int,
    moves: Int,
    elapsedSeconds: Int,
    isNewRecord: Boolean,
    playerCount: Int,
    playerScores: List<Int>,
    newlyUnlocked: Set<Int>,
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

            if (playerCount == 2) {
                // Endstand: Sieger-Pille hervorgehoben, bei Gleichstand beide.
                TwoPlayerResult(playerScores = playerScores)
            } else {
                WinStars(stars = stars)

                Spacer(Modifier.height(16.dp))

                // Kennzahlen: Züge und Zeit.
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatPill(iconColor = MonsterColors[1], iconText = "↺", value = moves.toString())
                    StatPill(iconColor = MonsterColors[7], iconText = "⏱", value = formatTime(elapsedSeconds))
                }

                if (isNewRecord) {
                    Spacer(Modifier.height(16.dp))
                    NewRecordBadge()
                }
            }

            if (newlyUnlocked.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                NewMonstersRow(monsterIds = newlyUnlocked)
            }

            Spacer(Modifier.height(40.dp))

            // Nochmal-Spielen-Button (kreisförmiger Neustart-Pfeil).
            ReplayButton(onClick = onPlayAgain)

            Spacer(Modifier.height(24.dp))

            // Home-Button
            val homeDesc = stringResource(R.string.cd_home)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[5])
                    .clickable { onHome() }
                    .semantics { contentDescription = homeDesc },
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

/** Endstand einer 2-Spieler-Partie: Sieger-Pille(n) mit Stern gekrönt. */
@Composable
private fun TwoPlayerResult(playerScores: List<Int>) {
    val best = playerScores.max()
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        playerScores.take(2).forEachIndexed { index, score ->
            val isWinner = score == best
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isWinner) {
                    Star(filled = true, color = MonsterYellow, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(4.dp))
                }
                PlayerPill(
                    playerIndex = index,
                    score = score,
                    active = isWinner,
                    modifier = Modifier.scale(if (isWinner) 1.15f else 0.95f),
                )
            }
        }
    }
}

/** Reihe der mit diesem Sieg neu freigeschalteten Monster. */
@Composable
private fun NewMonstersRow(monsterIds: Set<Int>) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.new_monsters),
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MonsterColors[3],
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x66FFFFFF))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            monsterIds.sorted().take(6).forEach { id ->
                MonsterFace(monsterId = id, modifier = Modifier.size(40.dp))
            }
        }
    }
}

/** Drei Sterne, die nacheinander „hereinpoppen"; erreichte Sterne leuchten. */
@Composable
private fun WinStars(stars: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            val pop = remember { Animatable(0f) }
            LaunchedEffect(stars) {
                pop.snapTo(0f)
                pop.animateTo(1f, animationSpec = tween(durationMillis = 350, delayMillis = 250 + i * 250))
            }
            val filled = i < stars
            Star(
                filled = filled,
                color = MonsterYellow,
                modifier = Modifier
                    .size(if (i == 1) 72.dp else 56.dp)
                    .scale(if (filled) pop.value else 1f),
            )
        }
    }
}

@Composable
private fun StatPill(iconColor: Color, iconText: String, value: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(iconColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(iconText, fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
    }
}

@Composable
private fun NewRecordBadge() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MonsterColors[2])
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Star(filled = true, color = Color.White, modifier = Modifier.size(24.dp))
        Text(
            text = stringResource(R.string.new_record),
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
        )
    }
}

private fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%d:%02d".format(m, s)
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
