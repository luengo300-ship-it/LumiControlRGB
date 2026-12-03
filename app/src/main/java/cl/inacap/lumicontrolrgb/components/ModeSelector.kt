package cl.inacap.lumicontrolrgb.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ModeSelector(
    selectedMode: String,
    onModeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = listOf(
        "Disco", "Descanso", "Navideño",
        "Rockero", "Relajado", "Lectura",
        "Diurno", "Estudio", "Noche"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        modes.chunked(3).forEach { rowModes ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowModes.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { onModeSelected(mode) },
                        label = { Text(mode) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowModes.size) {
                    Spacer(modifier = Modifier.width(0.dp).weight(1f))
                }
            }
        }
    }
}