package cl.inacap.lumicontrolrgb.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.ui.theme.LumiTextSoft

@Composable
fun LedPreview(
    color: Color,
    isOn: Boolean,
    brightness: Float,
    modifier: Modifier = Modifier
) {
    val previewColor = if (isOn) color.copy(alpha = 0.25f + (brightness / 100f) * 0.75f) else Color(0xFF8A96A3)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(previewColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(18.dp)
        ) {
            Text("VISTA PREVIA LED", fontWeight = FontWeight.ExtraBold)
            Text(
                text = if (isOn) "Brillo ${brightness.toInt()}%" else "Iluminación apagada",
                style = MaterialTheme.typography.bodyMedium,
                color = LumiTextSoft
            )
        }
    }
}