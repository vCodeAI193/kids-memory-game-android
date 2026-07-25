package com.memomonster.game.ui.theme

import androidx.compose.runtime.compositionLocalOf

/**
 * Barrierefreiheits-Schalter, die praktisch überall im UI gebraucht werden.
 * Als CompositionLocal, damit sie nicht durch jede Composable-Signatur
 * durchgereicht werden müssen.
 */

/** true = Dauer-Animationen (Hüpfen, Pulsieren, Parade, Konfetti) bleiben aus. */
val LocalReducedMotion = compositionLocalOf { false }

/** true = kräftigere Ränder und Kontraste auf Karten und Kacheln. */
val LocalHighContrast = compositionLocalOf { false }
