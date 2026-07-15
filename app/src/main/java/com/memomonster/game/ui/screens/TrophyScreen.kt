package com.memomonster.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.model.Achievement
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.components.Star
import com.memomonster.game.ui.components.grayscale
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.MonsterYellow

/**
 * Trophäen-Screen: oben Statistik-Pillen (Partien, Siege, Bestzeit),
 * darunter das Abzeichen-Raster. Gesperrte Abzeichen sind graue Silhouetten.
 */
@Composable
fun TrophyScreen(
    stats: GameStats,
    unlockedMonsterCount: Int,
    totalMonsters: Int,
    highscores: Map<Difficulty, Highscore>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Kopfzeile: Zurück-Button + Titel.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val backDesc = stringResource(R.string.cd_back)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[5])
                    .clickable { onBack() }
                    .semantics { contentDescription = backDesc },
                contentAlignment = Alignment.Center,
            ) {
                BackArrowGlyph()
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.trophy_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MonsterColors[5],
            )
        }

        // Statistik-Pillen.
        val bestTime = if (stats.fastestWinSeconds > 0) {
            "%d:%02d".format(stats.fastestWinSeconds / 60, stats.fastestWinSeconds % 60)
        } else {
            "–"
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatChip(
                iconColor = MonsterColors[1],
                iconText = "▶",
                value = stats.gamesStarted.toString(),
                description = stringResource(R.string.cd_stat_games, stats.gamesStarted),
            )
            StatChip(
                iconColor = MonsterColors[3],
                iconText = "★",
                value = stats.gamesWon.toString(),
                description = stringResource(R.string.cd_stat_wins, stats.gamesWon),
            )
            StatChip(
                iconColor = MonsterColors[7],
                iconText = "⏱",
                value = bestTime,
                description = stringResource(R.string.cd_stat_best_time, bestTime),
            )
        }

        Spacer(Modifier.size(20.dp))

        // Abzeichen-Raster.
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = Achievement.entries.toList(), key = { it.name }) { achievement ->
                AchievementBadge(
                    achievement = achievement,
                    unlocked = achievement.isUnlocked(stats, unlockedMonsterCount, totalMonsters, highscores),
                )
            }
        }
    }
}

@Composable
private fun StatChip(iconColor: Color, iconText: String, value: String, description: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(iconColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(iconText, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(8.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF3E2723))
    }
}

@Composable
private fun AchievementBadge(achievement: Achievement, unlocked: Boolean) {
    val desc = stringResource(achievement.descriptionRes())
    val medalColor = when (achievement) {
        Achievement.FIRST_WIN -> MonsterColors[3]
        Achievement.PERFECT -> MonsterColors[2]
        Achievement.DILIGENT -> MonsterColors[1]
        Achievement.MASTER -> MonsterColors[5]
        Achievement.COLLECTOR -> MonsterColors[4]
        Achievement.PRO -> MonsterColors[0]
        Achievement.LIGHTNING -> MonsterColors[7]
        Achievement.TEAM -> MonsterColors[6]
    }

    val badgeModifier = if (unlocked) Modifier else Modifier.grayscale().alpha(0.35f)

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = badgeModifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(CircleShape)
                .background(medalColor),
            contentAlignment = Alignment.Center,
        ) {
            when (achievement) {
                Achievement.FIRST_WIN -> Star(filled = true, color = Color.White, modifier = Modifier.size(36.dp))
                Achievement.PERFECT -> Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) { Star(filled = true, color = Color.White, modifier = Modifier.size(16.dp)) }
                }
                Achievement.DILIGENT -> BadgeNumber("10")
                Achievement.MASTER -> BadgeNumber("25")
                Achievement.COLLECTOR -> MonsterFace(monsterId = 2, modifier = Modifier.size(44.dp))
                Achievement.PRO -> Star(filled = true, color = MonsterYellow, modifier = Modifier.size(38.dp))
                Achievement.LIGHTNING -> LightningGlyph()
                Achievement.TEAM -> Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    MonsterFace(monsterId = 0, modifier = Modifier.size(26.dp))
                    MonsterFace(monsterId = 5, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}

@Composable
private fun BadgeNumber(text: String) {
    Text(
        text = text,
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
        color = Color.White,
    )
}

@Composable
private fun LightningGlyph() {
    Canvas(modifier = Modifier.size(34.dp)) {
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
private fun BackArrowGlyph() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val stroke = size.minDimension * 0.14f
        val path = Path().apply {
            moveTo(size.width * 0.6f, size.height * 0.2f)
            lineTo(size.width * 0.3f, size.height * 0.5f)
            lineTo(size.width * 0.6f, size.height * 0.8f)
        }
        drawPath(path, Color.White, style = Stroke(width = stroke))
    }
}

private fun Achievement.descriptionRes(): Int = when (this) {
    Achievement.FIRST_WIN -> R.string.achievement_first_win
    Achievement.PERFECT -> R.string.achievement_perfect
    Achievement.DILIGENT -> R.string.achievement_diligent
    Achievement.MASTER -> R.string.achievement_master
    Achievement.COLLECTOR -> R.string.achievement_collector
    Achievement.PRO -> R.string.achievement_pro
    Achievement.LIGHTNING -> R.string.achievement_lightning
    Achievement.TEAM -> R.string.achievement_team
}
