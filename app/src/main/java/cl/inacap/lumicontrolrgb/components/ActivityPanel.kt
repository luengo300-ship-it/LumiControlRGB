package cl.inacap.lumicontrolrgb.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.device.DeviceActivity

@Composable
fun ActivityPanel(
    entries: List<DeviceActivity>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onTest: () -> Unit,
    onInvalid: () -> Unit
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Actividad del dispositivo", style = MaterialTheme.typography.titleMedium)
            val latest = entries.firstOrNull()
            Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                if (latest == null) {
                    Text("Todavía no se han enviado comandos.")
                } else {
                    ActivityEntry(latest)
                }
            }

            if (expanded) {
                OutlinedButton(onClick = onTest, modifier = Modifier.fillMaxWidth()) {
                    Text("Probar conexión con un comando")
                }
                OutlinedButton(onClick = onInvalid, modifier = Modifier.fillMaxWidth()) {
                    Text("Simular comando inválido")
                }
                entries.drop(1).forEach { entry ->
                    HorizontalDivider()
                    ActivityEntry(entry)
                }
            }
            OutlinedButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
                Text(if (expanded) "Ocultar registro y pruebas" else "Ver registro y pruebas")
            }
        }
    }
}

@Composable
private fun ActivityEntry(entry: DeviceActivity) {
    Text(entry.command, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    val message = entry.response.message
    Text(
        text = if (entry.response.success) message else "Error · ${message.removePrefix("Error: ")}",
        style = MaterialTheme.typography.bodySmall,
        color = if (entry.response.success) Color(0xFF176043) else MaterialTheme.colorScheme.error
    )
}
