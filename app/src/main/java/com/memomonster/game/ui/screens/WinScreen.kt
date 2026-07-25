package com.memomonster.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.components.HomeGlyph
import com.memomonster.game.ui.components.IconValuePill
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.PlayerPill
import com.memomonster.game.ui.components.RoundIconButton
import com.memomonster.game.ui.components.Star
import com.memomonster.game.ui.components.formatTime
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.AccentNav
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.MonsterYellow
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.sin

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
    // Monster dieser Partie – sie ziehen als Sieger-Parade über den Bildschirm.
    paradeMonsters: List<Int> = emptyList(),
    customSpec: MonsterSpec? = null,
    playerAvatars: List<Int> = DEFAULT_PLAYER_AVATARS,
    showSleepHint: Boolean = false,
    onDismissSleepHint: () -> Unit = {},
    // Koop: zu zweit gemeinsam gespielt – es gibt keinen Verlierer.
    coop: Boolean = false,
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

            if (playerCount == 2 && coop) {
                // Koop: ein gemeinsames Ergebnis, beide Spielfiguren gewinnen.
                CoopResult(playerScores = playerScores, playerAvatars = playerAvatars)
            } else if (playerCount == 2) {
                // Endstand: Sieger-Pille hervorgehoben, bei Gleichstand beide.
                TwoPlayerResult(playerScores = playerScores, playerAvatars = playerAvatars)
            } else {
                WinStars(stars = stars)

                Spacer(Modifier.height(16.dp))

                // Kennzahlen: Züge und Zeit.
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconValuePill(iconColor = MonsterColors[1], iconText = "↺", value = moves.toString())
                    IconValuePill(iconColor = MonsterColors[7], iconText = "⏱", value = formatTime(elapsedSeconds))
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
            RoundIconButton(
                color = AccentNav,
                contentDescription = stringResource(R.string.cd_home),
                onClick = onHome,
                size = 64.dp,
            ) { HomeGlyph(modifier = Modifier.size(30.dp)) }
        }

        // Sieger-Parade am unteren Rand: die Monster der Partie ziehen vorbei.
        if (!LocalReducedMotion.current) {
            MonsterParade(
                monsterIds = paradeMonsters,
                customSpec = customSpec,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        // Konfetti liegt über allem und ignoriert Klicks.
        if (!LocalReducedMotion.current) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = celebrationParties(),
            )
        }

        // Schlafenszeit: müdes Monster schlägt eine Pause vor (Opt-in).
        if (showSleepHint) {
            SleepHintOverlay(onDismiss = onDismissSleepHint)
        }
    }
}

/**
 * Sieger-Parade: Die Monster der gewonnenen Partie laufen von rechts nach
 * links durchs Bild und wippen dabei. Das eigene Monster führt die Parade an.
 */
@Composable
private fun MonsterParade(
    monsterIds: List<Int>,
    customSpec: MonsterSpec?,
    modifier: Modifier = Modifier,
) {
    if (monsterIds.isEmpty()) return
    val transition = rememberInfiniteTransition(label = "parade")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
        ),
        label = "walk",
    )

    val desc = stringResource(R.string.cd_parade)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .semantics { contentDescription = desc },
    ) {
        val gap = 72.dp
        val totalWidth = maxWidth + gap * monsterIds.size
        monsterIds.forEachIndexed { index, monsterId ->
            // Wippen: jedes Monster hebt sich leicht versetzt vom Boden ab.
            val bob = sin((progress * 8f + index * 0.7f) * PI).toFloat() * 6f
            val x = maxWidth + gap * index - totalWidth * progress
            val cellModifier = Modifier
                .offset(x = x, y = bob.dp)
                .size(60.dp)
            if (monsterId == CUSTOM_MONSTER_ID && customSpec != null) {
                MonsterFace(spec = customSpec, modifier = cellModifier, blinking = true)
            } else {
                MonsterFace(monsterId = monsterId, modifier = cellModifier, blinking = true)
            }
        }
    }
}

/**
 * Sanfte Schlafenszeit-Erinnerung: ein müdes Monster unter dem Mond.
 * Tippen schließt den Hinweis – niemand wird zum Aufhören gezwungen.
 */
@Composable
private fun SleepHintOverlay(onDismiss: () -> Unit) {
    val desc = stringResource(R.string.cd_sleep_hint)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6151033))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                MoonGlyph(modifier = Modifier.size(64.dp))
                Spacer(Modifier.width(12.dp))
                // Drei Zs, die nach oben kleiner werden.
                Column(horizontalAlignment = Alignment.Start) {
                    ZGlyph(modifier = Modifier.size(26.dp))
                    ZGlyph(modifier = Modifier.size(20.dp))
                    ZGlyph(modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            MonsterFace(
                monsterId = 3,
                modifier = Modifier.size(140.dp),
                sleeping = true,
            )
        }
    }
}

@Composable
private fun MoonGlyph(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val m = size.minDimension
        drawCircle(Color(0xFFFFF59D), radius = m * 0.42f, center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.5f))
        // Ausgestanzter Kreis erzeugt die Mondsichel.
        drawCircle(
            color = Color(0xE6151033),
            radius = m * 0.36f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.38f),
        )
    }
}

@Composable
private fun ZGlyph(modifier: Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.16f
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.2f)
            lineTo(w * 0.85f, h * 0.2f)
            lineTo(w * 0.15f, h * 0.8f)
            lineTo(w * 0.85f, h * 0.8f)
        }
        drawPath(
            path = path,
            color = Color(0xFFFFF59D),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
        )
    }
}

/**
 * Koop-Endstand: Beide Spielfiguren stehen nebeneinander unter einem Stern,
 * dazwischen die gemeinsam gefundenen Paare. Es gibt bewusst keinen Verlierer.
 */
@Composable
private fun CoopResult(playerScores: List<Int>, playerAvatars: List<Int>) {
    val together = playerScores.take(2).sum()
    val desc = stringResource(R.string.cd_coop_result, together)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics { contentDescription = desc },
    ) {
        Star(filled = true, color = MonsterYellow, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MonsterFace(
                monsterId = playerAvatars.getOrElse(0) { 0 },
                modifier = Modifier.size(64.dp),
                blinking = true,
            )
            Text(
                text = together.toString(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = AccentNav,
            )
            MonsterFace(
                monsterId = playerAvatars.getOrElse(1) { 5 },
                modifier = Modifier.size(64.dp),
                blinking = true,
            )
        }
    }
}

/** Endstand einer 2-Spieler-Partie: Sieger-Pille(n) mit Stern gekrönt. */
@Composable
private fun TwoPlayerResult(playerScores: List<Int>, playerAvatars: List<Int>) {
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
                    avatarId = playerAvatars.getOrElse(index) { index * 5 },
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
            color = AccentAction,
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
    val reducedMotion = LocalReducedMotion.current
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
                    .scale(if (reducedMotion) 1f else 1f + jump * 0.1f),
                blinking = true,
            )
        }
    }
}

@Composable
private fun ReplayButton(onClick: () -> Unit) {
    val reducedMotion = LocalReducedMotion.current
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

    RoundIconButton(
        color = AccentAction,
        contentDescription = stringResource(R.string.play_again),
        onClick = onClick,
        modifier = Modifier.scale(if (reducedMotion) 1f else pulse),
        size = 130.dp,
    ) {
        ReplayGlyph(modifier = Modifier.size(64.dp).rotate(if (reducedMotion) 0f else spin))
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
