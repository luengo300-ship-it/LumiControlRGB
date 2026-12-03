package cl.inacap.lumicontrolrgb.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.components.ActivityPanel
import cl.inacap.lumicontrolrgb.components.CadenceControls
import cl.inacap.lumicontrolrgb.components.LedPreview
import cl.inacap.lumicontrolrgb.components.LevelSlider
import cl.inacap.lumicontrolrgb.components.ModeControls
import cl.inacap.lumicontrolrgb.components.RgbControls
import cl.inacap.lumicontrolrgb.device.DeviceSnapshot
import cl.inacap.lumicontrolrgb.model.DeviceCommand
import cl.inacap.lumicontrolrgb.model.LightingMode

private val tabs = listOf("Ambiente", "Color", "Modos")
private val environments = listOf(
    LightingMode.DIURNO,
    LightingMode.LECTURA,
    LightingMode.ESTUDIO,
    LightingMode.DESCANSO,
    LightingMode.NOCHE
)

@Composable
fun ControlScreen(
    snapshot: DeviceSnapshot,
    onCommand: (DeviceCommand) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onBack: () -> Unit
) {
    val state = snapshot.lighting
    val connected = snapshot.connected
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showActivity by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "LUMI Control RGB",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onBack) { Text("Volver") }
            }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dispositivo virtual", style = MaterialTheme.typography.labelLarge)
                        Text(
                            if (connected) "Conectado" else "Desconectado",
                            color = if (connected) Color(0xFF176043) else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    FilledTonalButton(onClick = if (connected) onDisconnect else onConnect) {
                        Text(if (connected) "Desconectar" else "Conectar")
                    }
                }
            }
            LedPreview(state, connected) {
                onCommand(if (state.powered) DeviceCommand.LedOff else DeviceCommand.LedOn)
            }
            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }
            LevelSlider(
                "Brillo", state.brightness, 100, connected,
                { onCommand(DeviceCommand.SetBrightness(it)) }, " %"
            )
            if (tab != 1) {
                CadenceControls(state.cadence, connected && state.supportsCadence) {
                    onCommand(DeviceCommand.SetSpeed(it.label))
                }
            }
            if (tab == 1) {
                RgbControls(state.rgb, connected) { onCommand(DeviceCommand.SetColor(it)) }
            } else {
                ModeControls(
                    if (tab == 0) environments else LightingMode.entries,
                    state.mode,
                    connected
                ) { onCommand(DeviceCommand.SetMode(it.label)) }
            }
            ActivityPanel(
                entries = snapshot.activity,
                expanded = showActivity,
                onToggle = { showActivity = !showActivity },
                onTest = { onCommand(DeviceCommand.SetBrightness(state.brightness)) },
                onInvalid = { onCommand(DeviceCommand.Invalid()) }
            )
        }
    }
}
