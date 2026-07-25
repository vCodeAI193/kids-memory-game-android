package com.memomonster.game.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.GameState
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.components.BoltGlyph
import com.memomonster.game.ui.components.GameGrid
import com.memomonster.game.ui.components.HomeGlyph
import com.memomonster.game.ui.components.IconValuePill
import com.memomonster.game.ui.components.MagnifierGlyph
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.PauseGlyph
import com.memomonster.game.ui.components.PlayGlyph
import com.memomonster.game.ui.components.PlayerPill
import com.memomonster.game.ui.components.RoundIconButton
import com.memomonster.game.ui.components.SwirlGlyph
import com.memomonster.game.ui.components.TutorialOverlay
import com.memomonster.game.ui.components.formatTime
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.AccentNav
import com.memomonster.game.ui.theme.AccentPause
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.TextDark
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt

/**
 * Spielbildschirm: Kopfzeile mit Home-, Pause-Button, Modus-abhängigen Anzeigen
 * (Timer/Züge, Spieler-Pillen oder Suchziel) und Jokern, darunter das
 * responsive Kartenraster. Bei Pause bzw. Tutorial liegt ein Overlay darüber.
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
    tableMode: Boolean = false,
    onUseWirbel: () -> Unit = {},
    onShake: () -> Unit = {},
) {
    // Schütteln mischt einmal pro Partie – nur in ruhigen Spielphasen.
    ShakeDetector(
        enabled = !state.shakeUsed && !state.isPaused && !state.isPreviewing && !state.isWon,
        onShake = onShake,
    )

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
                tableMode = tableMode,
                onUseWirbel = onUseWirbel,
            )

            // Textfreier Fortschritt: gefundene Paare als Reihe von Blöcken.
            if (state.mode != GameMode.ENDLESS && state.cards.isNotEmpty()) {
                PairProgress(
                    found = state.cards.count { it.isMatched } / 2,
                    total = state.difficulty.pairCount,
                )
            }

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
                suspenseIds = state.suspenseIds,
                hintId = state.hintId,
                deck = state.deck,
            )
        }

        // Mini-Konfetti-Burst bei Treffer-Serien (ab 2 in Folge).
        if (state.celebrations > 0 && !LocalReducedMotion.current) {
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
    tableMode: Boolean,
    onUseWirbel: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RoundIconButton(
            color = AccentNav,
            contentDescription = stringResource(R.string.cd_home),
            onClick = onHome,
        ) { HomeGlyph() }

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
                avatarId = state.playerAvatars.getOrElse(0) { 0 },
            )
            PlayerPill(
                playerIndex = 1,
                score = state.playerScores[1],
                active = state.currentPlayer == 1,
                modifier = Modifier.semantics { contentDescription = p2Desc },
                avatarId = state.playerAvatars.getOrElse(1) { 5 },
                // Tisch-Modus: Anzeige dem gegenübersitzenden Kind zuwenden.
                upsideDown = tableMode,
            )
        } else if (state.mode == GameMode.ENDLESS) {
            // Endlos: Es zählt nur, wie viele Paare am Stück gefunden wurden.
            val pairs = state.playerScores.sum()
            val pairsDesc = stringResource(R.string.cd_endless_pairs, pairs)
            IconValuePill(
                iconColor = MonsterColors[3],
                iconText = "∞",
                value = pairs.toString(),
                modifier = Modifier.semantics { contentDescription = pairsDesc },
            )
        } else {
            val timeDesc = stringResource(R.string.cd_elapsed_time, formatTime(state.elapsedSeconds))
            IconValuePill(
                iconColor = MonsterColors[7],
                iconText = "⏱",
                value = formatTime(state.elapsedSeconds),
                modifier = Modifier.semantics { contentDescription = timeDesc },
            )

            val movesDesc = stringResource(R.string.cd_move_count, state.moves)
            IconValuePill(
                iconColor = MonsterColors[1],
                iconText = "↺",
                value = state.moves.toString(),
                modifier = Modifier.semantics { contentDescription = movesDesc },
            )
        }

        // Serien-Flamme: Ab zwei Treffern in Folge lodert es sichtbar.
        if (state.streak >= 2) {
            val streakDesc = stringResource(R.string.cd_streak, state.streak)
            IconValuePill(
                iconColor = MonsterColors[2],
                iconText = "🔥",
                value = state.streak.toString(),
                modifier = Modifier.semantics { contentDescription = streakDesc },
            )
        }

        // Joker gibt es im Solo-Spiel von Klassik und Endlos.
        if ((state.mode == GameMode.CLASSIC || state.mode == GameMode.ENDLESS) &&
            state.playerCount == 1
        ) {
            if (state.wirbelCharges > 0) {
                JokerButton(
                    charges = state.wirbelCharges,
                    color = MonsterColors[5],
                    contentDescription = stringResource(R.string.cd_joker_wirbel, state.wirbelCharges),
                    onClick = onUseWirbel,
                ) { SwirlGlyph() }
            }

            JokerButton(
                charges = state.lupeCharges,
                color = MonsterColors[1],
                contentDescription = stringResource(R.string.cd_joker_lupe, state.lupeCharges),
                onClick = onUseLupe,
            ) { MagnifierGlyph() }

            JokerButton(
                charges = state.blitzCharges,
                color = MonsterColors[2],
                contentDescription = stringResource(R.string.cd_joker_blitz, state.blitzCharges),
                onClick = onUseBlitz,
            ) { BoltGlyph() }
        }

        RoundIconButton(
            color = if (pauseEnabled) AccentPause else Color(0xFFBDBDBD),
            contentDescription = stringResource(R.string.cd_pause),
            onClick = { if (pauseEnabled) onTogglePause() },
        ) { PauseGlyph() }
    }
}

/**
 * Textfreier Fortschritt: ein Block je Paar, gefundene Paare leuchten auf.
 * Kinder sehen so ohne Zahlen, wie weit sie sind.
 */
@Composable
private fun PairProgress(found: Int, total: Int) {
    if (total <= 0) return
    val desc = stringResource(R.string.cd_pair_progress, found, total)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .semantics { contentDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (index < found) MonsterColors[3] else Color(0x22000000)),
            )
        }
    }
}

/**
 * Erkennt kräftiges Schütteln über den Beschleunigungssensor. Fehlt der Sensor,
 * passiert schlicht nichts – das Feature ist ein Extra, keine Voraussetzung.
 */
@Composable
private fun ShakeDetector(enabled: Boolean, onShake: () -> Unit) {
    val context = LocalContext.current
    val currentOnShake by rememberUpdatedState(onShake)

    DisposableEffect(enabled, context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!enabled || manager == null || sensor == null) {
            return@DisposableEffect onDispose { }
        }

        var lastTrigger = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.values.size < 3) return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                val now = System.currentTimeMillis()
                // Deutlich über der Erdbeschleunigung und nicht zu oft nacheinander.
                if (gForce > 2.4f && now - lastTrigger > 1500) {
                    lastTrigger = now
                    currentOnShake()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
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
        MagnifierGlyph(tint = TextDark)
        Spacer(Modifier.width(8.dp))
        if (targetId == CUSTOM_MONSTER_ID && customSpec != null) {
            MonsterFace(spec = customSpec, modifier = Modifier.size(40.dp))
        } else {
            MonsterFace(monsterId = targetId, modifier = Modifier.size(40.dp))
        }
    }
}

/** Joker-Button mit Ladungs-Badge; ausgegraut ohne Ladungen. */
@Composable
private fun JokerButton(
    charges: Int,
    color: Color,
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box {
        RoundIconButton(
            color = if (charges > 0) color else Color(0xFFBDBDBD),
            contentDescription = contentDescription,
            onClick = onClick,
            enabled = charges > 0,
        ) { content() }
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
                    color = TextDark,
                )
            }
        }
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
            RoundIconButton(
                color = AccentAction,
                contentDescription = stringResource(R.string.cd_resume),
                onClick = onResume,
                size = 120.dp,
            ) { PlayGlyph(modifier = Modifier.size(52.dp)) }

            Spacer(Modifier.size(24.dp))

            RoundIconButton(
                color = AccentNav,
                contentDescription = stringResource(R.string.cd_home),
                onClick = onHome,
                size = 64.dp,
            ) { HomeGlyph() }
        }
    }
}
