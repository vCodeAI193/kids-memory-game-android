package com.memomonster.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.model.GameState
import com.memomonster.game.ui.components.GameGrid
import com.memomonster.game.ui.theme.MonsterColors

/**
 * Spielbildschirm: oben eine Kopfzeile mit Home-Button und Züge-Zähler,
 * darunter das responsive Kartenraster.
 */
@Composable
fun GameScreen(
    state: GameState,
    windowSizeClass: WindowSizeClass,
    onCardClick: (Int) -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp),
    ) {
        GameHeader(moves = state.moves, onHome = onHome)

        Spacer(Modifier.size(4.dp))

        GameGrid(
            cards = state.cards,
            columns = state.difficulty.columns,
            windowSizeClass = windowSizeClass,
            onCardClick = onCardClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun GameHeader(moves: Int, onHome: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Home-Button
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MonsterColors[5])
                .clickable { onHome() },
            contentAlignment = Alignment.Center,
        ) {
            HomeIcon()
        }

        Spacer(Modifier.weight(1f))

        // Züge-Zähler als große, kinderfreundliche Pille.
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MonsterColors[1]),
                contentAlignment = Alignment.Center,
            ) {
                Text("↺", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = moves.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun HomeIcon() {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val roof = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.95f, h * 0.5f)
            lineTo(w * 0.05f, h * 0.5f)
            close()
        }
        drawPath(roof, Color.White)
        drawRect(
            color = Color.White,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.2f, h * 0.5f),
            size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.4f),
        )
    }
}
