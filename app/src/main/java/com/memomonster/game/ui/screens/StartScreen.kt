package com.memomonster.game.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.DailyTask
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.Highscore
import com.memomonster.game.ui.components.CheckGlyph
import com.memomonster.game.ui.components.GearGlyph
import com.memomonster.game.ui.components.HeartGlyph
import com.memomonster.game.ui.components.InfinityGlyph
import com.memomonster.game.ui.components.MagnifierGlyph
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.NoteGlyph
import com.memomonster.game.ui.components.NumberFace
import com.memomonster.game.ui.components.PlayGlyph
import com.memomonster.game.ui.components.RoundIconButton
import com.memomonster.game.ui.components.ShapeFace
import com.memomonster.game.ui.components.StarRow
import com.memomonster.game.ui.components.TrophyGlyph
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.AccentNav
import com.memomonster.game.ui.theme.LocalHighContrast
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MonsterGreen
import com.memomonster.game.ui.theme.MonsterOrange
import com.memomonster.game.ui.theme.MonsterPurple
import com.memomonster.game.ui.theme.MonsterRed
import com.memomonster.game.ui.theme.TextDark
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

/**
 * Startbildschirm: Titel, drei tanzende Monster, Spielmodus-Umschalter (1/2 Spieler),
 * Schwierigkeitsauswahl mit erreichten Bestwert-Sternen, ein großer Play-Button
 * sowie Zugänge zum Sammelalbum und zu den Einstellungen.
 */
@Composable
fun StartScreen(
    onStart: (Difficulty, Int, GameMode, DeckType, Boolean) -> Unit,
    highscores: Map<Difficulty, Highscore>,
    onOpenSettings: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenTrophies: () -> Unit,
    modifier: Modifier = Modifier,
    onPokeMonster: (Int) -> Unit = {},
    playerAvatars: List<Int> = DEFAULT_PLAYER_AVATARS,
    onCycleAvatar: (Int) -> Unit = {},
    totalStars: Int = 0,
    dailyTask: DailyTask? = null,
    dailyProgress: Int = 0,
    dailyDone: Boolean = false,
) {
    var selected by remember { mutableStateOf(Difficulty.EASY) }
    var players by remember { mutableStateOf(1) }
    var mode by remember { mutableStateOf(GameMode.CLASSIC) }
    var deck by remember { mutableStateOf(DeckType.MONSTERS) }
    var coop by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BouncingMonsters(onPoke = onPokeMonster)

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Memo Monster",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = AccentNav,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(12.dp))

            // Sternenkonto und Tagesaufgabe: zwei kleine Anreize ohne Druck.
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StarAccount(totalStars = totalStars)
                if (dailyTask != null) {
                    DailyTaskPill(
                        task = dailyTask,
                        progress = dailyProgress,
                        done = dailyDone,
                        onPoke = onPokeMonster,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Spielmodus: Klassik (Auge), Klang (Note), Suchen (Lupe), Endlos (∞).
            // Klang, Suchen und Endlos sind 1-Spieler-Modi.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GameModeOption(GameMode.CLASSIC, mode == GameMode.CLASSIC) { mode = GameMode.CLASSIC }
                GameModeOption(GameMode.SOUND, mode == GameMode.SOUND) {
                    mode = GameMode.SOUND
                    players = 1
                    deck = DeckType.MONSTERS
                }
                GameModeOption(GameMode.SEARCH, mode == GameMode.SEARCH) {
                    mode = GameMode.SEARCH
                    players = 1
                    deck = DeckType.MONSTERS
                }
                GameModeOption(GameMode.ENDLESS, mode == GameMode.ENDLESS) {
                    mode = GameMode.ENDLESS
                    players = 1
                    deck = DeckType.MONSTERS
                }
            }

            Spacer(Modifier.height(14.dp))

            // Kartenmotive: Monster, Zahlen oder Formen – nur im Klassikmodus,
            // damit die Symbolzuordnung während einer Partie stabil bleibt.
            if (mode == GameMode.CLASSIC) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DeckType.entries.forEach { option ->
                        DeckOption(option, deck == option) { deck = option }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Spieleranzahl: allein oder zu zweit (Pass-and-Play, nur Klassik).
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PlayerModeOption(
                    playerCount = 1,
                    isSelected = players == 1,
                    avatars = playerAvatars,
                ) { players = 1 }
                PlayerModeOption(
                    playerCount = 2,
                    isSelected = players == 2,
                    avatars = playerAvatars,
                ) {
                    players = 2
                    mode = GameMode.CLASSIC
                }
            }

            // Zu zweit: Spielfiguren wählen und entscheiden, ob gemeinsam
            // (Koop) oder gegeneinander gespielt wird.
            if (players == 2) {
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AvatarPicker(playerIndex = 0, monsterId = playerAvatars.getOrElse(0) { 0 }) {
                        onCycleAvatar(0)
                    }
                    CoopOption(isCoop = coop) { coop = !coop }
                    AvatarPicker(playerIndex = 1, monsterId = playerAvatars.getOrElse(1) { 5 }) {
                        onCycleAvatar(1)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Schwierigkeitsauswahl inkl. erreichter Bestwert-Sterne.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DifficultyOption(Difficulty.EASY, MonsterGreen, selected == Difficulty.EASY,
                    highscores[Difficulty.EASY]?.bestStars ?: 0) { selected = it }
                DifficultyOption(Difficulty.MEDIUM, MonsterOrange, selected == Difficulty.MEDIUM,
                    highscores[Difficulty.MEDIUM]?.bestStars ?: 0) { selected = it }
                DifficultyOption(Difficulty.HARD, MonsterRed, selected == Difficulty.HARD,
                    highscores[Difficulty.HARD]?.bestStars ?: 0) { selected = it }
                DifficultyOption(Difficulty.EXPERT, MonsterPurple, selected == Difficulty.EXPERT,
                    highscores[Difficulty.EXPERT]?.bestStars ?: 0) { selected = it }
            }

            Spacer(Modifier.height(28.dp))

            PlayButton(onClick = { onStart(selected, players, mode, deck, coop) })

            Spacer(Modifier.height(16.dp))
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

/**
 * Randfarbe einer Auswahlkachel: ausgewählt in Akzentfarbe, bei hohem
 * Kontrast dunkel und deutlich, sonst dezent.
 */
@Composable
private fun tileBorderColor(isSelected: Boolean, accent: Color): Color = when {
    isSelected -> accent
    LocalHighContrast.current -> TextDark
    else -> Color(0x33000000)
}

/** Randstärke einer Auswahlkachel – bei hohem Kontrast auch ungewählt kräftig. */
@Composable
private fun tileBorderWidth(isSelected: Boolean): Dp = when {
    isSelected -> 4.dp
    LocalHighContrast.current -> 3.dp
    else -> 2.dp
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
            GameMode.ENDLESS -> R.string.cd_mode_endless
        }
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) accent.copy(alpha = 0.15f) else Color(0x11000000))
            .border(
                width = tileBorderWidth(isSelected),
                color = tileBorderColor(isSelected, accent),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(role = Role.RadioButton) { onSelect() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                contentDescription = desc
                selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        when (mode) {
            GameMode.CLASSIC -> EyeIcon()
            GameMode.SOUND -> NoteGlyph(modifier = Modifier.size(30.dp), tint = TextDark)
            GameMode.SEARCH -> MagnifierGlyph(modifier = Modifier.size(30.dp), tint = TextDark)
            GameMode.ENDLESS -> InfinityGlyph(modifier = Modifier.size(30.dp), tint = TextDark)
        }
    }
}

/** Auswahlkachel für das Kartenmotiv: Monster, Zahlen oder Formen. */
@Composable
private fun DeckOption(deck: DeckType, isSelected: Boolean, onSelect: () -> Unit) {
    val accent = MonsterGreen
    val desc = stringResource(
        when (deck) {
            DeckType.MONSTERS -> R.string.cd_deck_monsters
            DeckType.NUMBERS -> R.string.cd_deck_numbers
            DeckType.SHAPES -> R.string.cd_deck_shapes
        }
    )
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) accent.copy(alpha = 0.15f) else Color(0x11000000))
            .border(
                width = tileBorderWidth(isSelected),
                color = tileBorderColor(isSelected, accent),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(role = Role.RadioButton) { onSelect() }
            .semantics {
                contentDescription = desc
                selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        when (deck) {
            DeckType.MONSTERS -> MonsterFace(monsterId = 1, modifier = Modifier.size(40.dp))
            DeckType.NUMBERS -> NumberFace(
                number = 3,
                variant = 0,
                modifier = Modifier.size(40.dp),
            )
            DeckType.SHAPES -> ShapeFace(
                shapeIndex = 2,
                variant = 0,
                modifier = Modifier.size(36.dp),
            )
        }
    }
}

/** Umschalter „gegeneinander ↔ gemeinsam" für das Spiel zu zweit. */
@Composable
private fun CoopOption(isCoop: Boolean, onToggle: () -> Unit) {
    val desc = stringResource(if (isCoop) R.string.cd_coop_on else R.string.cd_coop_off)
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCoop) MonsterGreen.copy(alpha = 0.2f) else Color(0x11000000))
            .border(
                width = if (isCoop) 4.dp else 2.dp,
                color = if (isCoop) MonsterGreen else Color(0x33000000),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(role = Role.Checkbox) { onToggle() }
            .semantics {
                contentDescription = desc
                selected = isCoop
            },
        contentAlignment = Alignment.Center,
    ) {
        if (isCoop) {
            HeartGlyph(modifier = Modifier.size(30.dp), tint = MonsterGreen)
        } else {
            // Gegeneinander: zwei Blitze, die aufeinander zeigen.
            Text(
                text = "⚔",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = TextDark,
            )
        }
    }
}

/** Sternenkonto: alle je erspielten Sterne auf einen Blick. */
@Composable
private fun StarAccount(totalStars: Int) {
    val desc = stringResource(R.string.cd_total_stars, totalStars)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x66FFFFFF))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = desc },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StarRow(filled = 1, total = 1, starSize = 20.dp, spacing = 0.dp)
        Text(
            text = " $totalStars",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = TextDark,
        )
    }
}

/**
 * Tagesaufgabe: „Finde heute X× dieses Monster." Fortschritt als Punktreihe,
 * erledigte Aufgabe bekommt ein Häkchen. Antippen lässt das Monster rufen.
 */
@Composable
private fun DailyTaskPill(
    task: DailyTask,
    progress: Int,
    done: Boolean,
    onPoke: (Int) -> Unit,
) {
    val desc = stringResource(R.string.cd_daily_task, task.targetCount, progress)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x66FFFFFF))
            .clickable(role = Role.Button) { onPoke(task.monsterId) }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = desc },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MonsterFace(monsterId = task.monsterId, modifier = Modifier.size(28.dp), blinking = true)
        if (done) {
            CheckGlyph(modifier = Modifier.size(22.dp), tint = MonsterGreen)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(task.targetCount) { index ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (index < progress) MonsterGreen else Color(0x33000000)),
                    )
                }
            }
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
    avatars: List<Int>,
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
                width = tileBorderWidth(isSelected),
                color = tileBorderColor(isSelected, accent),
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(role = Role.RadioButton) { onSelect() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .semantics {
                contentDescription = desc
                selected = isSelected
            },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonsterFace(monsterId = avatars.getOrElse(0) { 0 }, modifier = Modifier.size(36.dp))
        if (playerCount == 2) {
            MonsterFace(monsterId = avatars.getOrElse(1) { 5 }, modifier = Modifier.size(36.dp))
        }
    }
}

/**
 * Spielfigur wählen: Antippen schaltet zum nächsten Monster weiter, das sich
 * kurz mit seiner Stimme vorstellt. Textfrei und selbsterklärend.
 */
@Composable
private fun AvatarPicker(playerIndex: Int, monsterId: Int, onCycle: () -> Unit) {
    val desc = stringResource(R.string.cd_choose_avatar, playerIndex + 1)
    val accent = if (playerIndex == 0) AccentAction else MonsterOrange
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x11000000))
            .border(3.dp, accent, RoundedCornerShape(20.dp))
            .clickable(role = Role.Button) { onCycle() }
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        MonsterFace(
            monsterId = monsterId,
            modifier = Modifier.size(52.dp),
            blinking = true,
        )
    }
}

@Composable
private fun BouncingMonsters(onPoke: (Int) -> Unit) {
    val reducedMotion = LocalReducedMotion.current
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
            // Angestupste Monster quietschen – reine Spielzeug-Freude.
            val pokeDesc = stringResource(R.string.cd_poke_monster)
            MonsterFace(
                monsterId = monsterId,
                blinking = true,
                modifier = Modifier
                    .size(84.dp)
                    .scale(if (reducedMotion) 1f else 1f + offset * 0.06f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onPoke(monsterId) }
                    .semantics { contentDescription = pokeDesc },
            )
        }
    }
}

@Composable
private fun DifficultyOption(
    difficulty: Difficulty,
    color: Color,
    isSelected: Boolean,
    bestStars: Int,
    onSelect: (Difficulty) -> Unit,
) {
    val borderColor = tileBorderColor(isSelected, color)
    val desc = stringResource(
        when (difficulty) {
            Difficulty.EASY -> R.string.cd_difficulty_easy
            Difficulty.MEDIUM -> R.string.cd_difficulty_medium
            Difficulty.HARD -> R.string.cd_difficulty_hard
            Difficulty.EXPERT -> R.string.cd_difficulty_expert
        }
    )
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color.copy(alpha = 0.15f) else Color(0x11000000))
            .border(width = tileBorderWidth(isSelected), color = borderColor, shape = RoundedCornerShape(20.dp))
            .clickable(role = Role.RadioButton) { onSelect(difficulty) }
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .semantics {
                contentDescription = desc
                selected = isSelected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mini-Vorschau des echten Rasters: Kinder verstehen „wenige große
        // vs. viele kleine Karten" sofort – besser als abstrakte Punkte.
        MiniGridPreview(
            columns = difficulty.columns,
            rows = difficulty.rows,
            color = color,
        )
        Spacer(Modifier.height(8.dp))
        // Erreichte Bestwert-Sterne (grau, falls noch keine Runde gespielt).
        StarRow(filled = bestStars, total = 3, starSize = 14.dp, spacing = 2.dp)
    }
}

/** Zeichnet das Kartenraster eines Schwierigkeitsgrads als Miniatur. */
@Composable
private fun MiniGridPreview(columns: Int, rows: Int, color: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(width = 46.dp, height = 38.dp)) {
        val gap = 2.dp.toPx()
        val cellW = (size.width - gap * (columns - 1)) / columns
        val cellH = (size.height - gap * (rows - 1)) / rows
        val corner = androidx.compose.ui.geometry.CornerRadius(cellW * 0.25f, cellH * 0.25f)
        repeat(rows) { r ->
            repeat(columns) { c ->
                drawRoundRect(
                    color = color,
                    topLeft = Offset(c * (cellW + gap), r * (cellH + gap)),
                    size = androidx.compose.ui.geometry.Size(cellW, cellH),
                    cornerRadius = corner,
                )
            }
        }
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    val reducedMotion = LocalReducedMotion.current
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
        modifier = Modifier.scale(if (reducedMotion) 1f else pulse),
        size = 120.dp,
    ) {
        PlayGlyph(modifier = Modifier.size(56.dp))
    }
}
