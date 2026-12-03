package cl.inacap.lumicontrolrgb.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.components.ConnectionIndicator
import cl.inacap.lumicontrolrgb.components.LedPreview
import cl.inacap.lumicontrolrgb.components.ModeSelector
import cl.inacap.lumicontrolrgb.components.SectionCard
import cl.inacap.lumicontrolrgb.device.DeviceActivity
import cl.inacap.lumicontrolrgb.model.ConnectionState
import cl.inacap.lumicontrolrgb.model.DeviceCommand
import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.LightingState
import cl.inacap.lumicontrolrgb.model.RgbColor
import cl.inacap.lumicontrolrgb.ui.theme.LumiBlue
import cl.inacap.lumicontrolrgb.ui.theme.LumiTextSoft

@Composable
fun ControlScreen(
    lightingState: LightingState,
    connectionState: ConnectionState,
    statusMessage: String,
    activityLog: List<DeviceActivity>,
    onBack: () -> Unit,
    onCommand: (DeviceCommand) -> Unit,
    onSimulateConnectionLoss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ledColor = Color(
        lightingState.color.red / 255f,
        lightingState.color.green / 255f,
        lightingState.color.blue / 255f
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("LUMI Control", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Tira LED virtual", style = MaterialTheme.typography.bodyMedium, color = LumiTextSoft)
            }
            OutlinedButton(onClick = onBack) { Text("Salir") }
        }

        Spacer(Modifier.height(18.dp))
        ConnectionIndicator(isConnected = connectionState == ConnectionState.CONNECTED)
        Spacer(Modifier.height(14.dp))
        LedPreview(color = ledColor, isOn = lightingState.isOn, brightness = lightingState.brightness.toFloat())

        Spacer(Modifier.height(14.dp))
        SectionCard(title = "Comunicación simulada") {
            Text(statusMessage, color = LumiTextSoft)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    onCommand(if (connectionState == ConnectionState.CONNECTED) DeviceCommand.Disconnect else DeviceCommand.Connect)
                }) { Text(if (connectionState == ConnectionState.CONNECTED) "Desconectar" else "Conectar") }
                OutlinedButton(onClick = onSimulateConnectionLoss) { Text("Simular corte") }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { onCommand(DeviceCommand.Invalid("Formato de comando no reconocido")) }) {
                Text("Simular comando inválido")
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionCard(title = "Encendido y brillo") {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column {
                    Text(if (lightingState.isOn) "Iluminación encendida" else "Iluminación apagada", fontWeight = FontWeight.SemiBold)
                    Text("Comando enviado al dispositivo virtual", style = MaterialTheme.typography.bodySmall, color = LumiTextSoft)
                }
                Switch(checked = lightingState.isOn, onCheckedChange = { onCommand(DeviceCommand.SetPower(it)) })
            }
            Spacer(Modifier.height(12.dp))
            Text("Brillo: ${lightingState.brightness}%", fontWeight = FontWeight.SemiBold)
            Slider(
                value = lightingState.brightness.toFloat(),
                onValueChange = { onCommand(DeviceCommand.SetBrightness(it.toInt())) },
                valueRange = 0f..100f
            )
        }

        Spacer(Modifier.height(14.dp))
        SectionCard(title = "Color RGB") {
            Text("RGB: ${lightingState.color.red}, ${lightingState.color.green}, ${lightingState.color.blue}", color = LumiTextSoft)
            Spacer(Modifier.height(8.dp))
            ColorOptions(selected = lightingState.color) { color ->
                onCommand(DeviceCommand.SetRgb(color.red, color.green, color.blue))
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionCard(title = "Modos de iluminación") {
            ModeSelector(
                selectedMode = lightingState.mode.displayName,
                onModeSelected = { name ->
                    onCommand(DeviceCommand.SelectMode(LightingMode.values().first { it.displayName == name }))
                }
            )
            Spacer(Modifier.height(14.dp))
            Text(
                if (lightingState.mode.isDynamic) "Cadencia: ${lightingState.cadence}%" else "Modo estático: cadencia deshabilitada",
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = lightingState.cadence.toFloat(),
                onValueChange = { onCommand(DeviceCommand.SetCadence(it.toInt())) },
                valueRange = 0f..100f,
                enabled = lightingState.mode.isDynamic
            )
        }

        Spacer(Modifier.height(14.dp))
        SectionCard(title = "Actividad del dispositivo") {
            if (activityLog.isEmpty()) {
                Text("Aún no se han enviado comandos.", color = LumiTextSoft)
            } else {
                activityLog.takeLast(4).reversed().forEach { activity ->
                    Text("${activity.action}: ${activity.detail}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onCommand(DeviceCommand.SetBrightness(lightingState.brightness)) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = LumiBlue)
        ) { Text("REENVIAR CONFIGURACIÓN") }
    }
}

private data class ColorOption(val name: String, val color: RgbColor)

@Composable
private fun ColorOptions(selected: RgbColor, onColorSelected: (RgbColor) -> Unit) {
    val options = listOf(
        ColorOption("Azul", RgbColor(33, 150, 243)),
        ColorOption("Rojo", RgbColor(229, 57, 53)),
        ColorOption("Verde", RgbColor(46, 173, 98)),
        ColorOption("Violeta", RgbColor(126, 87, 194)),
        ColorOption("Blanco", RgbColor(245, 248, 255))
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.chunked(3).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowOptions.forEach { option ->
                    OutlinedButton(
                        onClick = { onColorSelected(option.color) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (selected == option.color) LumiBlue else MaterialTheme.colorScheme.onSurface
                        )
                    ) { Text(option.name) }
                }
                repeat(3 - rowOptions.size) { Spacer(Modifier.width(0.dp).weight(1f)) }
            }
        }
    }
}