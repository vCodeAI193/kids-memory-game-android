package com.memomonster.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.memomonster.game.R
import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.Card as CardModel
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.theme.CardBackAccent
import com.memomonster.game.ui.theme.CardBackColor
import com.memomonster.game.ui.theme.LocalHighContrast
import com.memomonster.game.ui.theme.LocalReducedMotion
import com.memomonster.game.ui.theme.MatchGlow
import com.memomonster.game.ui.theme.MonsterPurple
import com.memomonster.game.ui.theme.TextDark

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
    theme: Int = 0,
    // Klang-Modus: Vorderseite zeigt eine Note statt des Monsters (bis zum Treffer).
    hideMonster: Boolean = false,
    // Lupe-Joker: Karte zeigt vorübergehend ihre Vorderseite.
    isPeeking: Boolean = false,
    // Aussehen des selbst gestalteten Monsters (für CUSTOM_MONSTER_ID).
    customSpec: MonsterSpec? = null,
    // Spannungsmoment: Karte zoomt kurz heran, bevor die Entscheidung fällt.
    isSuspense: Boolean = false,
    // Sanfte Hilfe: Karte „zwinkert" (kleiner Puls), ohne sich umzudrehen.
    isHinted: Boolean = false,
    // Kartenmotive dieser Partie (Monster, Zahlen oder Formen).
    deck: DeckType = DeckType.MONSTERS,
    // Fortlaufender Symbolindex des Motivs (Zahl bzw. Form) in diesem Deck.
    symbolIndex: Int = 0,
) {
    val reducedMotion = LocalReducedMotion.current
    val highContrast = LocalHighContrast.current

    // 0f = Rückseite, 180f = Vorderseite
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched || isPeeking) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "cardFlip",
    )

    // Treffer lässt die Karte kurz größer wirken; im Spannungsmoment
    // zoomen beide Karten leicht heran.
    val matchScale by animateFloatAsState(
        targetValue = when {
            isSuspense -> 1.1f
            card.isMatched -> 1.06f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 300),
        label = "matchScale",
    )

    // Hilfe-Zwinkern: zwei kleine Pulse.
    val hint = remember { Animatable(1f) }
    LaunchedEffect(isHinted, reducedMotion) {
        if (isHinted && !reducedMotion) {
            hint.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 800
                    1f at 0
                    1.1f at 150
                    1f at 300
                    1.08f at 450
                    1f at 600
                },
            )
        } else {
            hint.snapTo(1f)
        }
    }

    // Austeil-Animation: Karten „poppen" beim Erscheinen gestaffelt herein.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            enter.snapTo(1f)
        } else {
            enter.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 350, delayMillis = enterIndex * 35),
            )
        }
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
    // Dynamische Beschreibung für TalkBack: verdeckt / aufgedeckt / gefunden.
    // Im Klang-Modus wird die Monsternummer nicht verraten.
    val monsterNumber = card.monsterId + 1
    val cardDesc = when {
        card.isMatched -> stringResource(R.string.cd_card_matched, monsterNumber)
        card.isFaceUp && hideMonster -> stringResource(R.string.cd_card_sound)
        card.isFaceUp -> stringResource(R.string.cd_card_revealed, monsterNumber)
        else -> stringResource(R.string.cd_card_hidden)
    }

    Card(
        modifier = modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .graphicsLayer {
                val e = enter.value
                alpha = e
                val s = (0.6f + 0.4f * e) * matchScale * hint.value
                scaleX = s
                scaleY = s
                rotationY = rotation
                rotationZ = shake.value
                cameraDistance = 12f * density
            }
            .semantics { contentDescription = cardDesc },
        shape = RoundedCornerShape(18.dp),
        // Hoher Kontrast: klare dunkle Kante um jede Karte.
        border = if (highContrast) BorderStroke(3.dp, TextDark) else null,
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
                    CardFront(
                        card = card,
                        hideMonster = hideMonster,
                        customSpec = customSpec,
                        deck = deck,
                        symbolIndex = symbolIndex,
                    )
                }
            } else {
                CardBack(theme = theme)
            }
        }
    }
}

@Composable
private fun CardFront(
    card: CardModel,
    hideMonster: Boolean,
    customSpec: MonsterSpec?,
    deck: DeckType,
    symbolIndex: Int,
) {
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
        if (hideMonster && !card.isMatched) {
            // Klang-Modus: erst der Treffer enthüllt das Monster.
            NoteGlyph(modifier = Modifier.fillMaxSize().padding(20.dp), tint = MonsterPurple)
        } else if (deck == DeckType.NUMBERS) {
            // Zahlen-Deck: Ziffer und Punktemenge gehören zusammen.
            NumberFace(
                number = symbolIndex + 1,
                variant = card.faceVariant,
                modifier = Modifier.fillMaxSize().padding(10.dp),
            )
        } else if (deck == DeckType.SHAPES) {
            // Formen-Deck: gefüllte Form und Umriss gehören zusammen.
            ShapeFace(
                shapeIndex = symbolIndex,
                variant = card.faceVariant,
                modifier = Modifier.fillMaxSize().padding(10.dp),
            )
        } else {
            val spec = if (card.monsterId == CUSTOM_MONSTER_ID) {
                customSpec ?: MonsterSpec.fromId(0)
            } else {
                MonsterSpec.fromId(card.monsterId)
            }
            MonsterFace(
                spec = spec,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                // Aufgedeckte Monster blinzeln gelegentlich – sie leben.
                blinking = true,
            )
        }
    }
}


@Composable
private fun CardBack(theme: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCardBackTheme(theme)
        }
    }
}

/** Anzahl der verfügbaren Kartenrücken-Designs. */
const val CARD_THEME_COUNT = 8

/** Siege, die zum Freischalten des jeweiligen Themes nötig sind. */
val CARD_THEME_WINS_REQUIRED = listOf(0, 3, 10, 20, 30, 45, 60, 80)

/**
 * Zeichnet einen Kartenrücken. Wird von der Spielkarte und den
 * Mini-Vorschauen in den Einstellungen gemeinsam genutzt.
 * 0 = Standard (lila), 1 = Sterne (grün), 2 = Regenbogen, 3 = Nachthimmel,
 * 4 = Wellen, 5 = Punkteraster, 6 = Zickzack, 7 = Blüten.
 */
fun DrawScope.drawCardBackTheme(theme: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val m = size.minDimension
    when (theme) {
        1 -> {
            // Sterne auf grünem Verlauf
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF2E7D32), Color(0xFF66BB6A)),
                )
            )
            val positions = listOf(
                Offset(0.30f, 0.28f), Offset(0.70f, 0.22f),
                Offset(0.50f, 0.55f), Offset(0.26f, 0.75f), Offset(0.74f, 0.72f),
            )
            positions.forEach { p ->
                drawStar(Offset(size.width * p.x, size.height * p.y), m * 0.09f, Color(0x66FFFFFF))
            }
        }
        2 -> {
            // Regenbogen-Streifen
            val stripes = listOf(
                Color(0xFFF44336), Color(0xFFFF9800), Color(0xFFFFEB3B),
                Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFF7C4DFF),
            )
            val stripeH = size.height / stripes.size
            stripes.forEachIndexed { i, c ->
                drawRect(
                    color = c,
                    topLeft = Offset(0f, i * stripeH),
                    size = androidx.compose.ui.geometry.Size(size.width, stripeH + 1f),
                )
            }
        }
        3 -> {
            // Nachthimmel mit Mond und Sternen
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1A237E), Color(0xFF311B92)),
                )
            )
            // Mond (Kreis mit ausgestanztem Kreis)
            drawCircle(Color(0xFFFFF59D), radius = m * 0.16f, center = Offset(cx + m * 0.10f, cy - m * 0.16f))
            drawCircle(Color(0xFF1A237E), radius = m * 0.13f, center = Offset(cx + m * 0.18f, cy - m * 0.22f))
            listOf(
                Offset(0.25f, 0.30f), Offset(0.30f, 0.68f), Offset(0.72f, 0.62f), Offset(0.60f, 0.82f),
            ).forEach { p ->
                drawCircle(Color(0x99FFFFFF), radius = m * 0.03f, center = Offset(size.width * p.x, size.height * p.y))
            }
        }
        4 -> {
            // Wellen auf Türkis
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF00838F), Color(0xFF4DD0E1)),
                )
            )
            repeat(4) { row ->
                val wave = androidx.compose.ui.graphics.Path()
                val y = size.height * (0.2f + row * 0.2f)
                wave.moveTo(0f, y)
                var x = 0f
                while (x < size.width) {
                    wave.quadraticBezierTo(
                        x + m * 0.12f, y - m * 0.10f,
                        x + m * 0.24f, y,
                    )
                    x += m * 0.24f
                }
                drawPath(
                    path = wave,
                    color = Color(0x66FFFFFF),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = m * 0.05f),
                )
            }
        }
        5 -> {
            // Punkteraster auf Sonnengelb
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF9A825), Color(0xFFFFD54F)),
                )
            )
            val step = m * 0.22f
            var y = step * 0.6f
            while (y < size.height) {
                var x = step * 0.6f
                while (x < size.width) {
                    drawCircle(Color(0x55FFFFFF), radius = m * 0.045f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
        6 -> {
            // Zickzack auf Pink
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFAD1457), Color(0xFFF06292)),
                )
            )
            repeat(5) { row ->
                val zig = androidx.compose.ui.graphics.Path()
                val y = size.height * (0.12f + row * 0.19f)
                zig.moveTo(0f, y)
                var x = 0f
                var up = true
                while (x < size.width) {
                    x += m * 0.16f
                    zig.lineTo(x, if (up) y - m * 0.08f else y + m * 0.08f)
                    up = !up
                }
                drawPath(
                    path = zig,
                    color = Color(0x66FFFFFF),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = m * 0.04f),
                )
            }
        }
        7 -> {
            // Blüten auf Waldgrün
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1B5E20), Color(0xFF388E3C)),
                )
            )
            listOf(
                Offset(0.30f, 0.26f), Offset(0.72f, 0.34f), Offset(0.40f, 0.70f),
            ).forEach { p ->
                val fc = Offset(size.width * p.x, size.height * p.y)
                repeat(6) { petal ->
                    val angle = petal * Math.PI / 3
                    drawCircle(
                        color = Color(0x55FFFFFF),
                        radius = m * 0.06f,
                        center = Offset(
                            fc.x + (m * 0.09f * Math.cos(angle)).toFloat(),
                            fc.y + (m * 0.09f * Math.sin(angle)).toFloat(),
                        ),
                    )
                }
                drawCircle(Color(0x99FFF59D), radius = m * 0.05f, center = fc)
            }
        }
        else -> {
            // Standard: lila Verlauf mit drei Punkten
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(CardBackColor, CardBackAccent),
                )
            )
            val r = m * 0.10f
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx, cy - r * 1.6f))
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx - r * 1.5f, cy + r))
            drawCircle(Color(0x55FFFFFF), radius = r, center = Offset(cx + r * 1.5f, cy + r))
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = androidx.compose.ui.graphics.Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = -Math.PI / 2 + i * Math.PI / 5
        val x = center.x + (r * Math.cos(angle)).toFloat()
        val y = center.y + (r * Math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
