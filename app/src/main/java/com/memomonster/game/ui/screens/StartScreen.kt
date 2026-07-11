package com.memomonster.game.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.model.Difficulty
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.MonsterGreen
import com.memomonster.game.ui.theme.MonsterOrange
import com.memomonster.game.ui.theme.MonsterRed

/**
 * Startbildschirm: Titel, drei tanzende Monster, Schwierigkeitsauswahl
 * (als farbige Punkte) und ein großer Play-Button.
 */
@Composable
fun StartScreen(
    onStart: (Difficulty) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by remember { mutableStateOf(Difficulty.EASY) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BouncingMonsters()

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Memo Monster",
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            color = MonsterColors[5],
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(40.dp))

        // Schwierigkeitsauswahl: leicht / mittel / schwer als Sternreihen.
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DifficultyOption(Difficulty.EASY, MonsterGreen, 1, selected == Difficulty.EASY) { selected = it }
            DifficultyOption(Difficulty.MEDIUM, MonsterOrange, 2, selected == Difficulty.MEDIUM) { selected = it }
            DifficultyOption(Difficulty.HARD, MonsterRed, 3, selected == Difficulty.HARD) { selected = it }
        }

        Spacer(Modifier.height(48.dp))

        PlayButton(onClick = { onStart(selected) })
    }
}

@Composable
private fun BouncingMonsters() {
    val transition = rememberInfiniteTransition(label = "bounce")
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(0, 4, 6).forEachIndexed { index, monsterId ->
            val offset by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(700, delayMillis = index * 150),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bounce$index",
            )
            MonsterFace(
                monsterId = monsterId,
                modifier = Modifier
                    .size(84.dp)
                    .scale(1f + offset * 0.06f),
            )
        }
    }
}

@Composable
private fun DifficultyOption(
    difficulty: Difficulty,
    color: Color,
    stars: Int,
    isSelected: Boolean,
    onSelect: (Difficulty) -> Unit,
) {
    val borderColor = if (isSelected) color else Color(0x33000000)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color.copy(alpha = 0.15f) else Color(0x11000000))
            .border(width = if (isSelected) 4.dp else 2.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .clickable { onSelect(difficulty) }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i < stars) 20.dp else 14.dp)
                        .clip(CircleShape)
                        .background(if (i < stars) color else Color(0x33000000)),
                )
            }
        }
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "playPulse")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Box(
        modifier = Modifier
            .scale(pulse)
            .size(120.dp)
            .clip(CircleShape)
            .background(MonsterColors[3])
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        // Großes weißes Play-Dreieck.
        PlayTriangle()
    }
}

@Composable
private fun PlayTriangle() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.15f)
            lineTo(size.width * 0.2f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
            close()
        }
        drawPath(path, Color.White)
    }
}
