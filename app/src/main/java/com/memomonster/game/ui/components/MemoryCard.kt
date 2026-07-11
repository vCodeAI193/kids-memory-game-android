package com.memomonster.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.memomonster.game.R
import com.memomonster.game.model.Card as CardModel
import com.memomonster.game.ui.theme.CardBackAccent
import com.memomonster.game.ui.theme.CardBackColor
import com.memomonster.game.ui.theme.MatchGlow

/**
 * Eine einzelne Memory-Karte mit 3D-Flip-Animation (rotationY) und
 * Treffer-Animation (Scale + Aufleuchten).
 */
@Composable
fun MemoryCard(
    card: CardModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enterIndex: Int = 0,
    isShaking: Boolean = false,
) {
    // 0f = Rückseite, 180f = Vorderseite
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "cardFlip",
    )

    // Treffer lässt die Karte kurz größer wirken.
    val matchScale by animateFloatAsState(
        targetValue = if (card.isMatched) 1.06f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "matchScale",
    )

    // Austeil-Animation: Karten „poppen" beim Erscheinen gestaffelt herein.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 350, delayMillis = enterIndex * 35),
        )
    }

    // Fehlversuch: kurzes Kopfschütteln (rotationZ-Keyframes).
    val shake = remember { Animatable(0f) }
    LaunchedEffect(isShaking) {
        if (isShaking) {
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 380
                    0f at 0
                    8f at 60
                    -8f at 160
                    6f at 250
                    -4f at 320
                    0f at 380
                },
            )
        } else {
            shake.snapTo(0f)
        }
    }

    val showFront = rotation > 90f
    val cardDesc = stringResource(R.string.cd_card)

    Card(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .graphicsLayer {
                val e = enter.value
                alpha = e
                val s = (0.6f + 0.4f * e) * matchScale
                scaleX = s
                scaleY = s
                rotationY = rotation
                rotationZ = shake.value
                cameraDistance = 12f * density
            }
            .semantics { contentDescription = cardDesc },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        onClick = onClick,
        enabled = !card.isFaceUp && !card.isMatched,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (showFront) {
                // Vorderseite ist gegenläufig gespiegelt, damit das Monster
                // nach dem Flip korrekt (nicht seitenverkehrt) erscheint.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    contentAlignment = Alignment.Center,
                ) {
                    CardFront(card = card)
                }
            } else {
                CardBack()
            }
        }
    }
}

@Composable
private fun CardFront(card: CardModel) {
    val glow = if (card.isMatched) MatchGlow else Color.White
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        // Hintergrund leuchtet bei einem Treffer auf.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow, Color.White),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.7f,
                )
            )
        }
        MonsterFace(
            monsterId = card.monsterId,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        )
    }
}

@Composable
private fun CardBack() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(CardBackColor, CardBackAccent),
                )
            )
            // Verspieltes Fragezeichen-Ersatz: drei Punkte in Sternform.
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.10f
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx, cy - r * 1.6f))
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx - r * 1.5f, cy + r))
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx + r * 1.5f, cy + r))
        }
    }
}
