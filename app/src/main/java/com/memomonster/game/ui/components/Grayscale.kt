package com.memomonster.game.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

/**
 * Entsättigt den Inhalt vollständig (graue Silhouette) – genutzt für noch
 * nicht entdeckte Monster im Sammelalbum und gesperrte Erfolge/Themes.
 */
fun Modifier.grayscale(): Modifier = this.then(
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
