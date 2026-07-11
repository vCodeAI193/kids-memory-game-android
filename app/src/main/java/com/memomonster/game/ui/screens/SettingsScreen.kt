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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.memomonster.game.model.GameSettings
import com.memomonster.game.ui.theme.MonsterColors

/**
 * Einstellungen: Umschalter für Ton, Musik und Haptik. Für Eltern gedacht,
 * daher mit Text-Labels und großen, klaren Schaltern.
 */
@Composable
fun SettingsScreen(
    settings: GameSettings,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        // Kopfzeile mit Zurück-Button.
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                text = stringResource(R.string.settings_title),
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = MonsterColors[5],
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
            iconColor = MonsterColors[3],
            checked = settings.musicEnabled,
            onToggle = onToggleMusic,
        ) { MusicIcon() }

        Spacer(Modifier.size(16.dp))

        SettingRow(
            label = stringResource(R.string.setting_haptics),
            iconColor = MonsterColors[4],
            checked = settings.hapticsEnabled,
            onToggle = onToggleHaptics,
        ) { VibrationIcon() }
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
