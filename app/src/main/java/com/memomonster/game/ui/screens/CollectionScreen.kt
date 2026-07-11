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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memomonster.game.R
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.theme.MonsterColors

/**
 * Sammelalbum: Raster aller Monster. Freigeschaltete erscheinen bunt,
 * noch nicht entdeckte als graue Silhouette mit Fragezeichen.
 */
@Composable
fun CollectionScreen(
    unlocked: Set<Int>,
    totalMonsters: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Kopfzeile: Zurück-Button, Titel, Fortschritts-Pille.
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
                BackArrow()
            }

            Spacer(Modifier.width(16.dp))

            Text(
                text = stringResource(R.string.collection_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MonsterColors[5],
                modifier = Modifier.weight(1f),
            )

            // Fortschritt, z. B. „9/16"
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${unlocked.count { it in 0 until totalMonsters }}/$totalMonsters",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3E2723),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items = (0 until totalMonsters).toList(), key = { it }) { monsterId ->
                CollectionCell(
                    monsterId = monsterId,
                    isUnlocked = monsterId in unlocked,
                )
            }
        }
    }
}

@Composable
private fun CollectionCell(monsterId: Int, isUnlocked: Boolean) {
    val lockedDesc = stringResource(R.string.cd_locked_monster)
    val monsterDesc = stringResource(R.string.cd_monster)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .semantics { contentDescription = if (isUnlocked) monsterDesc else lockedDesc },
        contentAlignment = Alignment.Center,
    ) {
        if (isUnlocked) {
            MonsterFace(
                monsterId = monsterId,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            )
        } else {
            // Graue Silhouette des Monsters mit Fragezeichen darüber.
            MonsterFace(
                monsterId = monsterId,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .grayscale()
                    .alpha(0.35f),
            )
            QuestionMark()
        }
    }
}

/** Entsättigt den Inhalt vollständig (graue Silhouette). */
private fun Modifier.grayscale(): Modifier = this.then(
    Modifier.drawWithCache {
        val matrix = ColorMatrix().apply { setToSaturation(0f) }
        val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(matrix) }
        onDrawWithContent {
            drawIntoCanvas { canvas ->
                canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
            }
            drawContent()
            drawIntoCanvas { it.restore() }
        }
    }
)

@Composable
private fun QuestionMark() {
    Canvas(modifier = Modifier.size(30.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.16f
        // Bogen des Fragezeichens
        val hook = Path().apply {
            moveTo(w * 0.25f, h * 0.28f)
            cubicTo(w * 0.25f, h * 0.05f, w * 0.75f, h * 0.05f, w * 0.75f, h * 0.30f)
            cubicTo(w * 0.75f, h * 0.50f, w * 0.5f, h * 0.48f, w * 0.5f, h * 0.66f)
        }
        drawPath(hook, Color(0xCC3E2723), style = Stroke(width = stroke))
        // Punkt
        drawCircle(Color(0xCC3E2723), radius = stroke * 0.55f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.9f))
    }
}

@Composable
private fun BackArrow() {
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
