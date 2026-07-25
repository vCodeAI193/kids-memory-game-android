package com.memomonster.game.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.memomonster.game.model.Card
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.model.landscapeColumns
import com.memomonster.game.model.symbolIndices

/**
 * Responsives Kartenraster. Im Hochformat folgt die Spaltenzahl dem
 * Schwierigkeitsgrad; im Querformat werden die Karten auf genau zwei Reihen
 * verteilt (Leicht 6×2, Mittel 8×2, Schwer 10×2), damit nichts scrollen muss.
 * Auf Tablets/breiten Bildschirmen wird die Rasterbreite begrenzt und das
 * Padding vergrößert, damit die Karten nicht riesig werden.
 */
@Composable
fun GameGrid(
    cards: List<Card>,
    columns: Int,
    windowSizeClass: WindowSizeClass,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    shakingIds: Set<Int> = emptySet(),
    theme: Int = 0,
    hideMonsters: Boolean = false,
    isPeeking: Boolean = false,
    customSpec: MonsterSpec? = null,
    suspenseIds: Set<Int> = emptySet(),
    hintId: Int? = null,
    deck: DeckType = DeckType.MONSTERS,
) {
    val isExpanded = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact

    // Zahlen und Formen brauchen je Motiv einen eigenen Symbolindex.
    val symbols = if (deck == DeckType.MONSTERS) emptyMap() else symbolIndices(cards)

    val horizontalPadding = if (isExpanded) 24.dp else 12.dp
    val spacing = if (isExpanded) 12.dp else 6.dp

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val isLandscape = maxWidth > maxHeight
        // Querformat: zwei Reihen, damit das gesamte Feld ohne Scrollen sichtbar ist.
        val effectiveColumns = if (isLandscape) landscapeColumns(cards.size) else columns
        val maxGridWidth = when {
            isLandscape -> Int.MAX_VALUE.dp
            isExpanded -> 640.dp
            else -> Int.MAX_VALUE.dp
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(effectiveColumns.coerceAtLeast(1)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxGridWidth),
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            itemsIndexed(items = cards, key = { _, card -> card.id }) { index, card ->
                MemoryCard(
                    card = card,
                    onClick = { onCardClick(card.id) },
                    enterIndex = index,
                    isShaking = card.id in shakingIds,
                    theme = theme,
                    hideMonster = hideMonsters,
                    isPeeking = isPeeking,
                    customSpec = customSpec,
                    isSuspense = card.id in suspenseIds,
                    isHinted = card.id == hintId,
                    deck = deck,
                    symbolIndex = symbols[card.monsterId] ?: 0,
                )
            }
        }
    }
}
