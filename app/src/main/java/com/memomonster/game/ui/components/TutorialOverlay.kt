package com.memomonster.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.memomonster.game.R
import com.memomonster.game.ui.theme.MatchGlow
import com.memomonster.game.ui.theme.MonsterColors
import kotlinx.coroutines.delay

// Demo-Monster für das Tutorial.
private const val DEMO_MONSTER = 4

/**
 * Textfreies Tutorial über dem Spielfeld: Eine animierte Hand deckt in einer
 * Endlosschleife zwei Beispielkarten auf, die ein Paar bilden und aufleuchten.
 * Der große Play-Button unten schließt das Overlay dauerhaft.
 */
@Composable
fun TutorialOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var card1Up by remember { mutableStateOf(false) }
    var card2Up by remember { mutableStateOf(false) }
    var showCheck by remember { mutableStateOf(false) }
    var handTap by remember { mutableStateOf(false) }
    val handX = remember { Animatable(0f) } // 0 = über Karte 1, 1 = über Karte 2

    // Demo-Schleife: zeigen -> antippen -> umdrehen -> Paar -> Häkchen -> reset.
    LaunchedEffect(Unit) {
        while (true) {
            card1Up = false
            card2Up = false
            showCheck = false
            handX.snapTo(0f)
            delay(600)

            handTap = true
            delay(250)
            handTap = false
            card1Up = true
            delay(700)

            handX.animateTo(1f, animationSpec = tween(600))
            handTap = true
            delay(250)
            handTap = false
            card2Up = true
            delay(500)

            showCheck = true
            delay(1500)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xCC241B33))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Demo-Bereich: zwei Karten + Hand + Häkchen.
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    DemoCard(isFaceUp = card1Up, isMatched = showCheck)
                    DemoCard(isFaceUp = card2Up, isMatched = showCheck)
                }

                // Hand gleitet zwischen den Karten und „tippt" mit kurzem Puls.
                val tapScale by animateFloatAsState(
                    targetValue = if (handTap) 0.8f else 1f,
                    animationSpec = tween(150),
                    label = "handTap",
                )
                HandPointer(
                    modifier = Modifier
                        .offset(
                            x = (-62).dp + 124.dp * handX.value,
                            y = 46.dp,
                        )
                        .size(56.dp)
                        .scale(tapScale),
                )

                if (showCheck) {
                    CheckMark(
                        modifier = Modifier
                            .offset(y = (-78).dp)
                            .size(48.dp),
                    )
                }
            }

            Spacer(Modifier.height(56.dp))

            // Verstanden -> Spiel starten.
            val doneDesc = stringResource(R.string.cd_tutorial_done)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[3])
                    .clickable(onClick = onDismiss)
                    .semantics { contentDescription = doneDesc },
                contentAlignment = Alignment.Center,
            ) {
                PlayGlyph()
            }
        }
    }
}

@Composable
private fun DemoCard(isFaceUp: Boolean, isMatched: Boolean) {
    val rotation by animateFloatAsState(
        targetValue = if (isFaceUp) 180f else 0f,
        animationSpec = tween(400),
        label = "demoFlip",
    )
    val showFront = rotation > 90f

    Box(
        modifier = Modifier
            .size(100.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(16.dp))
            .background(if (showFront) (if (isMatched) MatchGlow else Color.White) else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        if (showFront) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                contentAlignment = Alignment.Center,
            ) {
                MonsterFace(monsterId = DEMO_MONSTER, modifier = Modifier.size(84.dp))
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCardBackTheme(0)
            }
        }
    }
}

@Composable
private fun HandPointer(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val skin = Color(0xFFFFCC80)
        val outline = Color(0xFFEF9A50)
        // Zeigefinger
        drawRoundRect(
            color = skin,
            topLeft = Offset(w * 0.42f, 0f),
            size = androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.55f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
        )
        // Handballen
        drawCircle(skin, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.68f))
        drawCircle(outline, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.68f), style = Stroke(width = w * 0.04f))
    }
}

@Composable
private fun CheckMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCircle(Color(0xFF4CAF50))
        val stroke = size.minDimension * 0.14f
        val path = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.52f)
            lineTo(size.width * 0.45f, size.height * 0.68f)
            lineTo(size.width * 0.74f, size.height * 0.34f)
        }
        drawPath(path, Color.White, style = Stroke(width = stroke))
    }
}

@Composable
private fun PlayGlyph() {
    Canvas(modifier = Modifier.size(48.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.15f)
            lineTo(size.width * 0.25f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
            close()
        }
        drawPath(path, Color.White)
    }
}
