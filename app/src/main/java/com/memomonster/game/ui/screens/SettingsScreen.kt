package com.memomonster.game.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import com.memomonster.game.R
import com.memomonster.game.model.GameSettings
import com.memomonster.game.ui.components.BackGlyph
import com.memomonster.game.ui.components.RoundIconButton
import com.memomonster.game.ui.components.CARD_THEME_COUNT
import com.memomonster.game.ui.components.CARD_THEME_WINS_REQUIRED
import com.memomonster.game.ui.components.Star
import com.memomonster.game.ui.components.drawCardBackTheme
import com.memomonster.game.ui.components.grayscale
import com.memomonster.game.ui.theme.AccentAction
import com.memomonster.game.ui.theme.AccentNav
import com.memomonster.game.ui.theme.AccentPause
import com.memomonster.game.ui.theme.MonsterColors
import com.memomonster.game.ui.theme.MonsterYellow

/**
 * Einstellungen: Umschalter für Ton, Musik und Haptik sowie die Auswahl des
 * Kartenrücken-Themes. Für Eltern gedacht, daher mit Text-Labels.
 */
@Composable
fun SettingsScreen(
    settings: GameSettings,
    selectedTheme: Int,
    gamesWon: Int,
    onSelectTheme: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleSleepReminder: () -> Unit = {},
    onToggleTableMode: () -> Unit = {},
    onToggleReducedMotion: () -> Unit = {},
    onToggleHighContrast: () -> Unit = {},
    onToggleParentLock: () -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
) {
    // Eltern-Schloss: Erst nach der kleinen Rechenaufgabe geht es weiter.
    var unlocked by remember(settings.parentLockEnabled) {
        mutableStateOf(!settings.parentLockEnabled)
    }
    if (!unlocked) {
        ParentGate(onBack = onBack, onSolved = { unlocked = true }, modifier = modifier)
        return
    }

    var showResetDialog by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        // Kopfzeile mit Zurück-Button.
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                color = AccentNav,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            ) { BackGlyph() }
            Spacer(Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.settings_title),
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = AccentNav,
            )
        }

        Spacer(Modifier.size(32.dp))

        SettingRow(
            label = stringResource(R.string.setting_sound),
            iconColor = MonsterColors[1],
            checked = settings.soundEnabled,
            onToggle = onToggleSound,
        ) { SoundIcon() }

        Spacer(Modifier.size(16.dp))

        SettingRow(
            label = stringResource(R.string.setting_music),
            iconColor = AccentAction,
            checked = settings.musicEnabled,
            onToggle = onToggleMusic,
        ) { MusicIcon() }

        Spacer(Modifier.size(16.dp))

        SettingRow(
            label = stringResource(R.string.setting_haptics),
            iconColor = AccentPause,
            checked = settings.hapticsEnabled,
            onToggle = onToggleHaptics,
        ) { VibrationIcon() }

        Spacer(Modifier.size(16.dp))

        // Tisch-Modus: Anzeige des zweiten Spielers steht auf dem Kopf.
        SettingRow(
            label = stringResource(R.string.setting_table_mode),
            iconColor = MonsterColors[4],
            checked = settings.tableModeEnabled,
            onToggle = onToggleTableMode,
        ) { TableModeIcon() }

        Spacer(Modifier.size(16.dp))

        // Schlafenszeit-Erinnerung (Opt-in für Eltern).
        SettingRow(
            label = stringResource(R.string.setting_sleep),
            iconColor = MonsterColors[6],
            checked = settings.sleepReminderEnabled,
            onToggle = onToggleSleepReminder,
        ) { MoonIcon() }

        Spacer(Modifier.size(16.dp))

        // Barrierefreiheit: weniger Bewegung, mehr Kontrast.
        SettingRow(
            label = stringResource(R.string.setting_reduced_motion),
            iconColor = MonsterColors[8],
            checked = settings.reducedMotion,
            onToggle = onToggleReducedMotion,
        ) { MotionIcon() }

        Spacer(Modifier.size(16.dp))

        SettingRow(
            label = stringResource(R.string.setting_high_contrast),
            iconColor = MonsterColors[9],
            checked = settings.highContrast,
            onToggle = onToggleHighContrast,
        ) { ContrastIcon() }

        Spacer(Modifier.size(16.dp))

        // Eltern-Schloss vor den Einstellungen.
        SettingRow(
            label = stringResource(R.string.setting_parent_lock),
            iconColor = MonsterColors[0],
            checked = settings.parentLockEnabled,
            onToggle = onToggleParentLock,
        ) { LockIcon() }

        Spacer(Modifier.size(24.dp))

        // Sprache im Spiel (unabhängig von der Systemsprache).
        Text(
            text = stringResource(R.string.setting_language),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.size(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LanguageOption("", R.string.language_system, settings.language, onSelectLanguage)
            LanguageOption("de", R.string.language_de, settings.language, onSelectLanguage)
            LanguageOption("en", R.string.language_en, settings.language, onSelectLanguage)
        }

        Spacer(Modifier.size(24.dp))

        // Kartenrücken-Theme: Mini-Vorschauen, gesperrte grau mit Siegzahl.
        Text(
            text = stringResource(R.string.setting_card_theme),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.size(12.dp))
        // Acht Designs, in zwei Reihen zu je vier.
        listOf(0 until 4, 4 until CARD_THEME_COUNT).forEach { range ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                range.forEach { theme ->
                    ThemePreview(
                        theme = theme,
                        isSelected = theme == selectedTheme,
                        isUnlocked = gamesWon >= CARD_THEME_WINS_REQUIRED[theme],
                        winsRequired = CARD_THEME_WINS_REQUIRED[theme],
                        onSelect = { onSelectTheme(theme) },
                    )
                }
            }
            Spacer(Modifier.size(8.dp))
        }

        Spacer(Modifier.size(32.dp))

        // Eltern-Funktion: gesamten Spielfortschritt zurücksetzen.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x14F44336))
                .border(2.dp, Color(0x66F44336), RoundedCornerShape(20.dp))
                .clickable { showResetDialog = true }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.setting_reset),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD32F2F),
            )
        }

        Spacer(Modifier.size(16.dp))
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.reset_confirm_title)) },
            text = { Text(stringResource(R.string.reset_confirm_text)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                ) {
                    Text(stringResource(R.string.reset_confirm_yes), color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.reset_confirm_no))
                }
            },
        )
    }
}

/**
 * Eltern-Schloss: eine kleine Malaufgabe, die Kinder im Zielalter noch nicht
 * lösen. Falsche Antworten kosten nichts – es wird einfach neu gefragt.
 */
@Composable
private fun ParentGate(onBack: () -> Unit, onSolved: () -> Unit, modifier: Modifier = Modifier) {
    // Die Aufgabe bleibt über Rotationen hinweg dieselbe.
    val left = remember { (6..9).random() }
    val right = remember { (6..9).random() }
    val correct = left * right
    val options = remember(left, right) {
        (setOf(correct) + setOf(correct + 4, correct - 3, correct + 9)).shuffled()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(
                color = AccentNav,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            ) { BackGlyph() }
        }

        Spacer(Modifier.size(48.dp))

        Text(
            text = stringResource(R.string.parent_gate_hint),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.size(16.dp))

        Text(
            text = "$left × $right = ?",
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            color = AccentNav,
        )

        Spacer(Modifier.size(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            options.forEach { option ->
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { if (option == correct) onSolved() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.toString(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Auswahl der Spielsprache: System, Deutsch oder Englisch. */
@Composable
private fun LanguageOption(
    code: String,
    labelRes: Int,
    current: String,
    onSelect: (String) -> Unit,
) {
    val isSelected = current == code
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) AccentAction.copy(alpha = 0.16f) else Color(0x11000000))
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) AccentAction else Color(0x22000000),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(role = Role.RadioButton) { onSelect(code) }
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .semantics { selected = isSelected },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(labelRes),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun ThemePreview(
    theme: Int,
    isSelected: Boolean,
    isUnlocked: Boolean,
    winsRequired: Int,
    onSelect: () -> Unit,
) {
    val desc = stringResource(R.string.cd_card_theme, theme + 1)
    Column(
        modifier = Modifier
            // Mindestens 48 dp Klickfläche für gute Bedienbarkeit.
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = isUnlocked, role = Role.RadioButton) { onSelect() }
            .border(
                width = if (isSelected) 4.dp else 1.dp,
                color = if (isSelected) AccentAction else Color(0x22000000),
                shape = RoundedCornerShape(14.dp),
            )
            .padding(8.dp)
            .semantics {
                contentDescription = desc
                selected = isSelected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val previewModifier = if (isUnlocked) Modifier else Modifier.grayscale().alpha(0.4f)
        Box(
            modifier = previewModifier
                .size(width = 44.dp, height = 58.dp)
                .clip(RoundedCornerShape(8.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCardBackTheme(theme)
            }
        }
        if (!isUnlocked) {
            Spacer(Modifier.size(4.dp))
            // Benötigte Siege bis zur Freischaltung.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Star(filled = true, color = MonsterYellow, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(3.dp))
                Text(
                    text = winsRequired.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    label: String,
    iconColor: Color,
    checked: Boolean,
    onToggle: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onToggle() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (checked) iconColor else Color(0xFFBDBDBD)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = label,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = iconColor,
            ),
        )
    }
}

// --- Symbole -----------------------------------------------------------------


@Composable
private fun SoundIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Lautsprecher-Körper
        val body = Path().apply {
            moveTo(w * 0.1f, h * 0.35f)
            lineTo(w * 0.3f, h * 0.35f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.5f, h * 0.85f)
            lineTo(w * 0.3f, h * 0.65f)
            lineTo(w * 0.1f, h * 0.65f)
            close()
        }
        drawPath(body, Color.White)
        // Schallwellen
        val stroke = w * 0.07f
        drawArc(Color.White, -45f, 90f, false,
            topLeft = Offset(w * 0.45f, h * 0.25f), size = Size(w * 0.3f, h * 0.5f),
            style = Stroke(width = stroke))
        drawArc(Color.White, -45f, 90f, false,
            topLeft = Offset(w * 0.55f, h * 0.15f), size = Size(w * 0.4f, h * 0.7f),
            style = Stroke(width = stroke))
    }
}

@Composable
private fun MusicIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f
        // zwei Notenhälse
        drawLine(Color.White, Offset(w * 0.35f, h * 0.2f), Offset(w * 0.35f, h * 0.75f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.75f, h * 0.12f), Offset(w * 0.75f, h * 0.65f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.35f, h * 0.2f), Offset(w * 0.75f, h * 0.12f), strokeWidth = stroke)
        // Notenköpfe
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.3f, h * 0.75f))
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.7f, h * 0.65f))
    }
}

@Composable
private fun MoonIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Mondsichel als geschlossener Pfad aus zwei Bögen – ohne Ausstanzen,
        // damit das Icon auf jedem Untergrund funktioniert.
        val crescent = Path().apply {
            moveTo(w * 0.68f, h * 0.12f)
            cubicTo(w * 0.30f, h * 0.20f, w * 0.30f, h * 0.80f, w * 0.68f, h * 0.88f)
            cubicTo(w * 0.42f, h * 0.72f, w * 0.42f, h * 0.28f, w * 0.68f, h * 0.12f)
            close()
        }
        drawPath(crescent, Color.White)
    }
}

@Composable
private fun TableModeIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Zwei Köpfe, die sich gegenübersitzen, dazwischen der Tisch.
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.2f, h * 0.3f))
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.8f, h * 0.7f))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.25f, h * 0.44f),
            size = Size(w * 0.5f, h * 0.12f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f, w * 0.06f),
        )
    }
}

@Composable
private fun MotionIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Laufendes Männchen als Kreis mit Bewegungsstrichen.
        drawCircle(Color.White, radius = w * 0.16f, center = Offset(w * 0.62f, h * 0.5f))
        val stroke = w * 0.08f
        drawLine(Color.White, Offset(w * 0.08f, h * 0.34f), Offset(w * 0.34f, h * 0.34f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.04f, h * 0.5f), Offset(w * 0.30f, h * 0.5f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.08f, h * 0.66f), Offset(w * 0.34f, h * 0.66f), strokeWidth = stroke)
    }
}

@Composable
private fun ContrastIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val m = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color.White, radius = m * 0.42f, center = center, style = Stroke(width = m * 0.09f))
        // Halbkreis gefüllt – klassisches Kontrast-Symbol.
        drawArc(
            color = Color.White,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - m * 0.42f, center.y - m * 0.42f),
            size = Size(m * 0.84f, m * 0.84f),
        )
    }
}

@Composable
private fun LockIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Bügel
        drawArc(
            color = Color.White,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.16f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.09f),
        )
        // Korpus
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.22f, h * 0.44f),
            size = Size(w * 0.56f, h * 0.40f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
        )
    }
}

@Composable
private fun VibrationIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        // Handy in der Mitte
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.38f, h * 0.2f),
            size = Size(w * 0.24f, h * 0.6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f, w * 0.05f),
        )
        val stroke = w * 0.08f
        // Vibrationslinien links/rechts
        drawLine(Color.White, Offset(w * 0.2f, h * 0.35f), Offset(w * 0.2f, h * 0.65f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.1f, h * 0.28f), Offset(w * 0.1f, h * 0.72f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.8f, h * 0.35f), Offset(w * 0.8f, h * 0.65f), strokeWidth = stroke)
        drawLine(Color.White, Offset(w * 0.9f, h * 0.28f), Offset(w * 0.9f, h * 0.72f), strokeWidth = stroke)
    }
}
