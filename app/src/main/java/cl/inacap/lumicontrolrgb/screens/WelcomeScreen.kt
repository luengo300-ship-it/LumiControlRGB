package cl.inacap.lumicontrolrgb.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.inacap.lumicontrolrgb.ui.theme.LumiBlue
import cl.inacap.lumicontrolrgb.ui.theme.LumiBlueLight
import cl.inacap.lumicontrolrgb.ui.theme.LumiTextSoft

@Composable
fun WelcomeScreen(
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "LUMI",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = LumiBlue
        )
        Text(
            text = "Control RGB",
            style = MaterialTheme.typography.titleLarge,
            color = LumiTextSoft
        )

        Spacer(modifier = Modifier.height(42.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LumiBlueLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Iluminación inteligente",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = LumiBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Controla una tira LED virtual, ajusta color, brillo y escenarios de iluminación.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = LumiTextSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(34.dp))

        Button(
            onClick = onEnter,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(MaterialTheme.shapes.large),
            colors = ButtonDefaults.buttonColors(containerColor = LumiBlue)
        ) {
            Text(
                text = "INGRESAR",
                fontWeight = FontWeight.Bold
            )
        }
    }
}