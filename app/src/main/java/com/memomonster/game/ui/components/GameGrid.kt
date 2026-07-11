package com.memomonster.game.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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

/**
 * Responsives Kartenraster. Die Spaltenzahl folgt dem Schwierigkeitsgrad,
 * auf Tablets/breiten Bildschirmen wird die Rasterbreite begrenzt und
 * das Padding vergrößert, damit die Karten nicht riesig werden.
 */
@Composable
fun GameGrid(
    cards: List<Card>,
    columns: Int,
    windowSizeClass: WindowSizeClass,
    onCardClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    shakingIds: Set<Int> = emptySet(),
) {
    val isExpanded = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact

    val maxGridWidth = if (isExpanded) 640.dp else Int.MAX_VALUE.dp
    val horizontalPadding = if (isExpanded) 24.dp else 12.dp
    val spacing = if (isExpanded) 12.dp else 6.dp

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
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
                )
            }
        }
    }
}
