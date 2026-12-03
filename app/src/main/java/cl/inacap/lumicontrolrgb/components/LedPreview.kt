package cl.inacap.lumicontrolrgb.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.lighting.LightingEffects
import cl.inacap.lumicontrolrgb.model.LightingState

@Composable
fun LedPreview(state: LightingState, connected: Boolean, onPower: () -> Unit) {
    val visible = connected && state.powered
    val animated = visible && state.supportsCadence && state.brightness > 0
    var elapsed by remember(animated, state.mode, state.cadence) { mutableLongStateOf(0L) }

    LaunchedEffect(animated, state.mode, state.cadence) {
        if (animated) {
            val start = withFrameMillis { it }
            while (true) {
                withFrameMillis { elapsed = it - start }
            }
        }
    }

    Column(
        Modifier.fillMaxWidth()
            .background(Color(0xFF102445), RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Tira LED virtual", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        !connected -> "Sin conexión"
                        state.powered -> "Encendida · ${state.brightness} %"
                        else -> "Apagada"
                    },
                    color = Color(0xFFB9CCE8),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = onPower, enabled = connected) {
                Text(if (state.powered) "Apagar" else "Encender")
            }
        }
        Canvas(Modifier.fillMaxWidth().height(78.dp)) {
            val rgb = LightingEffects.colorAt(state, elapsed)
            val lit = visible && (rgb.r > 0 || rgb.g > 0 || rgb.b > 0)
            val color = Color(rgb.r, rgb.g, rgb.b)
            val trackHeight = 28.dp.toPx()
            if (lit) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(color.copy(alpha = 0.42f), Color.Transparent),
                        center,
                        size.width / 2
                    ),
                    size.width / 2
                )
            }
            drawRoundRect(
                Color(0xFF08172E), Offset(0f, center.y - trackHeight / 2),
                Size(size.width, trackHeight), CornerRadius(trackHeight / 2)
            )
            val spacing = size.width / 14
            repeat(13) { index ->
                val point = Offset(spacing * (index + 1), center.y)
                drawCircle(if (lit) color.copy(alpha = 0.24f) else Color(0xFF203756), 9.dp.toPx(), point)
                drawCircle(if (lit) color else Color(0xFF30496A), 4.dp.toPx(), point)
            }
        }
        Text(
            state.mode?.label ?: "Color personalizado",
            color = Color(0xFFC9D9F0),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
