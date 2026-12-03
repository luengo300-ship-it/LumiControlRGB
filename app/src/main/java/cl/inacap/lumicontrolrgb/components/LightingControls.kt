package cl.inacap.lumicontrolrgb.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.model.Cadence
import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.RgbColor
import kotlin.math.roundToInt

@Composable
fun LevelSlider(
    label: String,
    value: Int,
    maximum: Int,
    enabled: Boolean,
    onCommit: (Int) -> Unit,
    suffix: String = ""
) {
    var draft by remember(value, enabled) { mutableIntStateOf(value) }
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text("$draft$suffix", style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = draft.toFloat(),
            onValueChange = { draft = it.roundToInt() },
            onValueChangeFinished = {
                if (draft != value) onCommit(draft)
            },
            valueRange = 0f..maximum.toFloat(),
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
        )
    }
}

@Composable
fun RgbControls(color: RgbColor, enabled: Boolean, onColor: (RgbColor) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(36.dp)
                    .background(Color(color.r, color.g, color.b), RoundedCornerShape(12.dp))
            )
            Text("Color RGB", style = MaterialTheme.typography.titleMedium)
        }
        LevelSlider("Rojo", color.r, 255, enabled, { onColor(color.copy(r = it)) })
        LevelSlider("Verde", color.g, 255, enabled, { onColor(color.copy(g = it)) })
        LevelSlider("Azul", color.b, 255, enabled, { onColor(color.copy(b = it)) })
    }
}

@Composable
fun ModeControls(
    modes: List<LightingMode>,
    selected: LightingMode?,
    enabled: Boolean,
    onMode: (LightingMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        modes.forEach { mode ->
            OutlinedCard(
                onClick = { onMode(mode) },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth()
                        .background(
                            if (mode == selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val rgb = mode.primaryRgb
                    Box(Modifier.size(24.dp).background(Color(rgb.r, rgb.g, rgb.b), CircleShape))
                    Column(Modifier.weight(1f)) {
                        Text(mode.label, fontWeight = FontWeight.SemiBold)
                        Text(mode.description, style = MaterialTheme.typography.bodySmall)
                    }
                    if (mode == selected) {
                        Text("Activo", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun CadenceControls(
    cadence: Cadence,
    enabled: Boolean,
    onCadence: (Cadence) -> Unit
) {
    Column {
        Text("Cadencia", style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Cadence.entries.forEach { speed ->
                FilterChip(
                    selected = speed == cadence,
                    onClick = { onCadence(speed) },
                    label = { Text(speed.label) },
                    enabled = enabled
                )
            }
        }
    }
}
