package com.memomonster.game.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.key
import com.memomonster.game.R
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.GameState
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.components.GameGrid
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.PlayerPill
import com.memomonster.game.ui.components.TutorialOverlay
import com.memomonster.game.ui.theme.MonsterColors
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

/**
 * Spielbildschirm: Kopfzeile mit Home-, Pause-Button, Timer und Züge-Zähler,
 * darunter das responsive Kartenraster. Bei Pause liegt ein Overlay darüber.
 */
@Composable
fun GameScreen(
    state: GameState,
    windowSizeClass: WindowSizeClass,
    onCardClick: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
    theme: Int = 0,
    showTutorial: Boolean = false,
    onDismissTutorial: () -> Unit = {},
    customSpec: MonsterSpec? = null,
    onUseLupe: () -> Unit = {},
    onUseBlitz: () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp),
        ) {
            GameHeader(
                state = state,
                pauseEnabled = !state.isPreviewing && !state.isWon,
                onTogglePause = onTogglePause,
                onHome = onHome,
                customSpec = customSpec,
                onUseLupe = onUseLupe,
                onUseBlitz = onUseBlitz,
            )

            Spacer(Modifier.size(4.dp))

            GameGrid(
                cards = state.cards,
                columns = state.difficulty.columns,
                windowSizeClass = windowSizeClass,
                onCardClick = onCardClick,
                modifier = Modifier.weight(1f),
                shakingIds = state.shakingIds,
                theme = theme,
                hideMonsters = state.mode == GameMode.SOUND,
                isPeeking = state.isPeeking,
                customSpec = customSpec,
            )
        }

        // Mini-Konfetti-Burst bei Treffer-Serien (ab 2 in Folge).
        if (state.celebrations > 0) {
            key(state.celebrations) {
                KonfettiView(
                    modifier = Modifier.fillMaxSize(),
                    parties = streakParty(),
                )
            }
        }

        if (state.isPaused) {
            PauseOverlay(onResume = onTogglePause, onHome = onHome)
        }

        // Textfreies Tutorial beim allerersten Spiel.
        if (showTutorial) {
            TutorialOverlay(onDismiss = onDismissTutorial)
        }
    }
}

private fun streakParty(): List<Party> {
    val colors = listOf(
        0xFFF44336.toInt(),
        0xFFFFC107.toInt(),
        0xFF4CAF50.toInt(),
        0xFF7C4DFF.toInt(),
    )
    return listOf(
        Party(
            speed = 8f,
            maxSpeed = 25f,
            damping = 0.9f,
            spread = 360,
            colors = colors,
            emitter = Emitter(duration = 300, timeUnit = TimeUnit.MILLISECONDS).max(30),
            position = Position.Relative(0.5, 0.35),
        ),
    )
}

@Composable
private fun GameHeader(
    state: GameState,
    pauseEnabled: Boolean,
    onTogglePause: () -> Unit,
    onHome: () -> Unit,
    customSpec: MonsterSpec?,
    onUseLupe: () -> Unit,
    onUseBlitz: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val homeDesc = stringResource(R.string.cd_home)
        CircleButton(
            color = MonsterColors[5],
            onClick = onHome,
            modifier = Modifier.semantics { contentDescription = homeDesc },
        ) {
            HomeIcon()
        }

        Spacer(Modifier.weight(1f))

        if (state.mode == GameMode.SEARCH) {
            // Suchspiel: Ziel-Pille „Wo ist dieses Monster?"
            state.searchTargetId?.let { target ->
                SearchTargetPill(targetId = target, customSpec = customSpec)
            }
        } else if (state.playerCount == 2) {
            // Zwei Spieler: Pillen mit Avatar und Paar-Zähler, aktiver Spieler markiert.
            val p1Desc = stringResource(R.string.cd_player_score, 1, state.playerScores[0])
            val p2Desc = stringResource(R.string.cd_player_score, 2, state.playerScores[1])
            PlayerPill(
                playerIndex = 0,
                score = state.playerScores[0],
                active = state.currentPlayer == 0,
                modifier = Modifier.semantics { contentDescription = p1Desc },
            )
            PlayerPill(
                playerIndex = 1,
                score = state.playerScores[1],
                active = state.currentPlayer == 1,
                modifier = Modifier.semantics { contentDescription = p2Desc },
            )
        } else {
            // Timer-Pille (mm:ss)
            val timeDesc = stringResource(R.string.cd_elapsed_time, formatTime(state.elapsedSeconds))
            InfoPill(
                iconColor = MonsterColors[7],
                iconText = "⏱",
                modifier = Modifier.semantics { contentDescription = timeDesc },
            ) {
                Text(
                    text = formatTime(state.elapsedSeconds),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // Züge-Zähler
            val movesDesc = stringResource(R.string.cd_move_count, state.moves)
            InfoPill(
                iconColor = MonsterColors[1],
                iconText = "↺",
                modifier = Modifier.semantics { contentDescription = movesDesc },
            ) {
                Text(
                    text = state.moves.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Joker gibt es nur im klassischen 1-Spieler-Modus.
        if (state.mode == GameMode.CLASSIC && state.playerCount == 1) {
            val lupeDesc = stringResource(R.string.cd_joker_lupe, state.lupeCharges)
            JokerButton(
                charges = state.lupeCharges,
                color = MonsterColors[1],
                onClick = onUseLupe,
                modifier = Modifier.semantics { contentDescription = lupeDesc },
            ) { JokerMagnifierIcon() }

            val blitzDesc = stringResource(R.string.cd_joker_blitz, state.blitzCharges)
            JokerButton(
                charges = state.blitzCharges,
                color = MonsterColors[2],
                onClick = onUseBlitz,
                modifier = Modifier.semantics { contentDescription = blitzDesc },
            ) { JokerBoltIcon() }
        }

        val pauseDesc = stringResource(R.string.cd_pause)
        CircleButton(
            color = if (pauseEnabled) MonsterColors[4] else Color(0xFFBDBDBD),
            onClick = { if (pauseEnabled) onTogglePause() },
            modifier = Modifier.semantics { contentDescription = pauseDesc },
        ) {
            PauseIcon()
        }
    }
}

/** Ziel-Anzeige im Suchspiel: Lupe + gesuchtes Monster. */
@Composable
private fun SearchTargetPill(targetId: Int, customSpec: MonsterSpec?) {
    val desc = stringResource(R.string.cd_search_target)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .semantics { contentDescription = desc },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JokerMagnifierIcon(tint = Color(0xFF3E2723))
        Spacer(Modifier.width(8.dp))
        if (targetId == CUSTOM_MONSTER_ID && customSpec != null) {
            MonsterFace(spec = customSpec, modifier = Modifier.size(40.dp))
        } else {
            MonsterFace(monsterId = targetId, modifier = Modifier.size(40.dp))
        }
    }
}

/** Runder Joker-Button mit Ladungs-Badge; ausgegraut ohne Ladungen. */
@Composable
private fun JokerButton(
    charges: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier) {
        CircleButton(
            color = if (charges > 0) color else Color(0xFFBDBDBD),
            onClick = { if (charges > 0) onClick() },
        ) {
            content()
        }
        if (charges > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = charges.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3E2723),
                )
            }
        }
    }
}

@Composable
private fun JokerMagnifierIcon(tint: Color = Color.White) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.11f
        drawCircle(
            tint,
            radius = w * 0.28f,
            center = Offset(w * 0.42f, h * 0.42f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
        )
        drawLine(tint, Offset(w * 0.63f, h * 0.63f), Offset(w * 0.9f, h * 0.9f), strokeWidth = stroke * 1.3f)
    }
}

@Composable
private fun JokerBoltIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val bolt = Path().apply {
            moveTo(w * 0.6f, 0f)
            lineTo(w * 0.2f, h * 0.55f)
            lineTo(w * 0.45f, h * 0.55f)
            lineTo(w * 0.4f, h)
            lineTo(w * 0.8f, h * 0.4f)
            lineTo(w * 0.55f, h * 0.4f)
            close()
        }
        drawPath(bolt, Color.White)
    }
}

@Composable
private fun InfoPill(
    iconColor: Color,
    iconText: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(iconColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(iconText, fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        content()
    }
}

@Composable
private fun CircleButton(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun PauseOverlay(onResume: () -> Unit, onHome: () -> Unit) {
    // Vollflächiges Overlay, fängt alle Klicks ab (Karten bleiben unantastbar).
    Box(
        modifier = Modifier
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
            val resumeDesc = stringResource(R.string.cd_resume)
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[3])
                    .clickable(onClick = onResume)
                    .semantics { contentDescription = resumeDesc },
                contentAlignment = Alignment.Center,
            ) {
                PlayTriangle()
            }
            Spacer(Modifier.size(24.dp))
            val homeDesc = stringResource(R.string.cd_home)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[5])
                    .clickable(onClick = onHome)
                    .semantics { contentDescription = homeDesc },
                contentAlignment = Alignment.Center,
            ) {
                HomeIcon()
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%d:%02d".format(m, s)
}

@Composable
private fun HomeIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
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
            topLeft = Offset(w * 0.2f, h * 0.5f),
            size = Size(w * 0.6f, h * 0.4f),
        )
    }
}

@Composable
private fun PauseIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val barW = w * 0.28f
        drawRect(Color.White, topLeft = Offset(w * 0.14f, h * 0.1f), size = Size(barW, h * 0.8f))
        drawRect(Color.White, topLeft = Offset(w * 0.58f, h * 0.1f), size = Size(barW, h * 0.8f))
    }
}

@Composable
private fun PlayTriangle() {
    Canvas(modifier = Modifier.size(52.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.15f)
            lineTo(size.width * 0.25f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
            close()
        }
        drawPath(path, Color.White)
    }
}
