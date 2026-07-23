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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.Highscore
import com.memomonster.game.ui.components.GearGlyph
import com.memomonster.game.ui.components.MagnifierGlyph
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.NoteGlyph
import com.memomonster.game.ui.components.PlayGlyph
import com.memomonster.game.ui.components.RoundIconButton
import com.memomonster.game.ui.components.StarRow
import com.memomonster.game.ui.components.TrophyGlyph
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.AccentNav
import com.memomonster.game.ui.theme.MonsterGreen
import com.memomonster.game.ui.theme.MonsterOrange
import com.memomonster.game.ui.theme.MonsterRed
import com.memomonster.game.ui.theme.TextDark
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Startbildschirm: Titel, drei tanzende Monster, Spielmodus-Umschalter (1/2 Spieler),
 * Schwierigkeitsauswahl mit erreichten Bestwert-Sternen, ein großer Play-Button
 * sowie Zugänge zum Sammelalbum und zu den Einstellungen.
 */
@Composable
fun StartScreen(
    onStart: (Difficulty, Int, GameMode) -> Unit,
    highscores: Map<Difficulty, Highscore>,
    onOpenSettings: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenTrophies: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by remember { mutableStateOf(Difficulty.EASY) }
    var players by remember { mutableStateOf(1) }
    var mode by remember { mutableStateOf(GameMode.CLASSIC) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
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
                color = AccentNav,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            // Spielmodus: Klassik (Auge), Klang (Note), Suchen (Lupe).
            // Klang und Suchen sind 1-Spieler-Modi.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GameModeOption(GameMode.CLASSIC, mode == GameMode.CLASSIC) { mode = GameMode.CLASSIC }
                GameModeOption(GameMode.SOUND, mode == GameMode.SOUND) {
                    mode = GameMode.SOUND
                    players = 1
                }
                GameModeOption(GameMode.SEARCH, mode == GameMode.SEARCH) {
                    mode = GameMode.SEARCH
                    players = 1
                }
            }

            Spacer(Modifier.height(16.dp))

            // Spieleranzahl: allein oder zu zweit (Pass-and-Play, nur Klassik).
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PlayerModeOption(playerCount = 1, isSelected = players == 1) { players = 1 }
                PlayerModeOption(playerCount = 2, isSelected = players == 2) {
                    players = 2
                    mode = GameMode.CLASSIC
                }
            }

            Spacer(Modifier.height(24.dp))

            // Schwierigkeitsauswahl inkl. erreichter Bestwert-Sterne.
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DifficultyOption(Difficulty.EASY, MonsterGreen, 1, selected == Difficulty.EASY,
                    highscores[Difficulty.EASY]?.bestStars ?: 0) { selected = it }
                DifficultyOption(Difficulty.MEDIUM, MonsterOrange, 2, selected == Difficulty.MEDIUM,
                    highscores[Difficulty.MEDIUM]?.bestStars ?: 0) { selected = it }
                DifficultyOption(Difficulty.HARD, MonsterRed, 3, selected == Difficulty.HARD,
                    highscores[Difficulty.HARD]?.bestStars ?: 0) { selected = it }
            }

            Spacer(Modifier.height(40.dp))

            PlayButton(onClick = { onStart(selected, players, mode) })
        }

        // Sammelalbum und Trophäen oben links.
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RoundIconButton(
                color = Color(0x22000000),
                contentDescription = stringResource(R.string.cd_collection),
                onClick = onOpenCollection,
            ) { MonsterFace(monsterId = 2, modifier = Modifier.size(38.dp)) }

            RoundIconButton(
                color = Color(0x22000000),
                contentDescription = stringResource(R.string.cd_trophies),
                onClick = onOpenTrophies,
            ) { TrophyGlyph() }
        }

        // Einstellungen-Zahnrad oben rechts.
        RoundIconButton(
            color = Color(0x22000000),
            contentDescription = stringResource(R.string.cd_settings),
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
        ) { GearGlyph() }
    }
}

/** Auswahlkachel für den Spielmodus – Auge (Klassik), Note (Klang), Lupe (Suchen). */
@Composable
private fun GameModeOption(
    mode: GameMode,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val accent = AccentNav
    val desc = stringResource(
        when (mode) {
            GameMode.CLASSIC -> R.string.cd_mode_classic
            GameMode.SOUND -> R.string.cd_mode_sound
            GameMode.SEARCH -> R.string.cd_mode_search
        }
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) accent.copy(alpha = 0.15f) else Color(0x11000000))
            .border(
                width = if (isSelected) 4.dp else 2.dp,
                color = if (isSelected) accent else Color(0x33000000),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable { onSelect() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        when (mode) {
            GameMode.CLASSIC -> EyeIcon()
            GameMode.SOUND -> NoteGlyph(modifier = Modifier.size(30.dp), tint = TextDark)
            GameMode.SEARCH -> MagnifierGlyph(modifier = Modifier.size(30.dp), tint = TextDark)
        }
    }
}

@Composable
private fun EyeIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        // Augenform (Mandel) über zwei Bögen
        val eye = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.05f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * 0.05f, w * 0.95f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * 0.95f, w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(eye, Color.White)
        drawPath(eye, TextDark, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.06f))
        drawCircle(TextDark, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

/** Auswahlkachel für 1 oder 2 Spieler – dargestellt über Monster-Avatare. */
@Composable
private fun PlayerModeOption(
    playerCount: Int,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val accent = AccentAction
    val desc = stringResource(
        if (playerCount == 1) R.string.cd_one_player else R.string.cd_two_players
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) accent.copy(alpha = 0.15f) else Color(0x11000000))
            .border(
                width = if (isSelected) 4.dp else 2.dp,
                color = if (isSelected) accent else Color(0x33000000),
                shape = RoundedCornerShape(20.dp),
            )
            .clickable { onSelect() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .semantics { contentDescription = desc },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonsterFace(monsterId = 0, modifier = Modifier.size(36.dp))
        if (playerCount == 2) {
            MonsterFace(monsterId = 5, modifier = Modifier.size(36.dp))
        }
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
    level: Int,
    isSelected: Boolean,
    bestStars: Int,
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
        // Schwierigkeits-Level als farbige Punkte.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i < level) 20.dp else 14.dp)
                        .clip(CircleShape)
                        .background(if (i < level) color else Color(0x33000000)),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        // Erreichte Bestwert-Sterne (grau, falls noch keine Runde gespielt).
        StarRow(filled = bestStars, total = 3, starSize = 16.dp, spacing = 3.dp)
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

    RoundIconButton(
        color = AccentAction,
        contentDescription = stringResource(R.string.play),
        onClick = onClick,
        modifier = Modifier.scale(pulse),
        size = 120.dp,
    ) {
        PlayGlyph(modifier = Modifier.size(56.dp))
    }
}
