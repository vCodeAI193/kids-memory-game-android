package com.memomonster.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.ui.components.MonsterFace
import com.memomonster.game.ui.theme.MonsterColors

/**
 * Monster-Werkstatt: Das Kind gestaltet ein eigenes Monster (Farbe, Form,
 * Hörner, Augen) mit großer Live-Vorschau. Das gespeicherte Monster erscheint
 * im Sammelalbum und mischt im Spiel mit.
 */
@Composable
fun EditorScreen(
    initialSpec: MonsterSpec?,
    onSave: (MonsterSpec) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var spec by remember {
        mutableStateOf(initialSpec ?: MonsterSpec(colorIndex = 0, bodyShape = 0, variant = 0, eyeCount = 2))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        // Kopfzeile: Zurück + Titel.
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
                BackGlyph()
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.editor_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MonsterColors[5],
            )
        }

        // Große Live-Vorschau.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x14000000)),
            contentAlignment = Alignment.Center,
        ) {
            MonsterFace(spec = spec, modifier = Modifier.size(160.dp))
        }

        Spacer(Modifier.height(20.dp))

        // Farbe: 10 Farbkreise.
        EditorRow {
            MonsterColors.forEachIndexed { index, color ->
                SelectableCircle(
                    isSelected = spec.colorIndex == index,
                    onSelect = { spec = spec.copy(colorIndex = index) },
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Körperform: 3 Varianten als Mini-Monster.
        EditorRow {
            repeat(3) { shape ->
                SelectableCircle(
                    isSelected = spec.bodyShape == shape,
                    onSelect = { spec = spec.copy(bodyShape = shape) },
                ) {
                    MonsterFace(spec = spec.copy(bodyShape = shape), modifier = Modifier.size(44.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Hörner/Kamm: 5 Varianten als Mini-Monster.
        EditorRow {
            repeat(5) { variant ->
                SelectableCircle(
                    isSelected = spec.variant == variant,
                    onSelect = { spec = spec.copy(variant = variant) },
                ) {
                    MonsterFace(spec = spec.copy(variant = variant), modifier = Modifier.size(44.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Augen: 2 oder 3.
        EditorRow {
            listOf(2, 3).forEach { eyes ->
                SelectableCircle(
                    isSelected = spec.eyeCount == eyes,
                    onSelect = { spec = spec.copy(eyeCount = eyes) },
                ) {
                    MonsterFace(spec = spec.copy(eyeCount = eyes), modifier = Modifier.size(44.dp))
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // Speichern (großes Häkchen).
        val saveDesc = stringResource(R.string.cd_editor_save)
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(84.dp)
                .clip(CircleShape)
                .background(MonsterColors[3])
                .clickable { onSave(spec) }
                .semantics { contentDescription = saveDesc },
            contentAlignment = Alignment.Center,
        ) {
            CheckGlyph()
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EditorRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun SelectableCircle(
    isSelected: Boolean,
    onSelect: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            // Mindestens 48 dp Klickfläche.
            .size(52.dp)
            .clip(CircleShape)
            .border(
                width = if (isSelected) 4.dp else 1.dp,
                color = if (isSelected) MonsterColors[3] else Color(0x33000000),
                shape = CircleShape,
            )
            .clickable { onSelect() },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun BackGlyph() {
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
private fun CheckGlyph() {
    Canvas(modifier = Modifier.size(40.dp)) {
        val stroke = size.minDimension * 0.14f
        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.55f)
            lineTo(size.width * 0.42f, size.height * 0.75f)
            lineTo(size.width * 0.8f, size.height * 0.28f)
        }
        drawPath(path, Color.White, style = Stroke(width = stroke))
    }
}
