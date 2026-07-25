package com.memomonster.game.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.AccentPause
import com.memomonster.game.ui.theme.TextDark

// Vorgabe-Avatare für Spieler 1 und 2, solange nichts anderes gewählt wurde.
val PlayerAvatarIds = DEFAULT_PLAYER_AVATARS

/**
 * Pille mit Monster-Avatar und Paar-Zähler eines Spielers.
 * Der aktive Spieler wird farbig umrandet und pulsiert leicht.
 * [avatarId] erlaubt ein selbst gewähltes Spieler-Monster; [upsideDown] dreht
 * die Pille für den Tisch-Modus (Kinder sitzen sich gegenüber).
 */
@Composable
fun PlayerPill(
    playerIndex: Int,
    score: Int,
    active: Boolean,
    modifier: Modifier = Modifier,
    avatarId: Int = PlayerAvatarIds[playerIndex.coerceIn(0, PlayerAvatarIds.lastIndex)],
    upsideDown: Boolean = false,
) {
    val accent = if (playerIndex == 0) AccentAction else AccentPause

    val pulse = if (active && !LocalReducedMotion.current) {
        val transition = rememberInfiniteTransition(label = "playerPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(500),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse",
        )
        value
    } else {
        1f
    }

    Row(
        modifier = modifier
            .scale(pulse)
            .rotate(if (upsideDown) 180f else 0f)
            .clip(RoundedCornerShape(24.dp))
            .background(if (active) Color.White else Color(0xAAFFFFFF))
            .border(
                width = if (active) 3.dp else 1.dp,
                color = if (active) accent else Color(0x22000000),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonsterFace(
            monsterId = avatarId,
            modifier = Modifier.size(34.dp),
            blinking = true,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = score.toString(),
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = TextDark,
        )
    }
}
