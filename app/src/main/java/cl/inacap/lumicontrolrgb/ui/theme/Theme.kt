package cl.inacap.lumicontrolrgb.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LumiColorScheme = lightColorScheme(
    primary = LumiBlue,
    onPrimary = LumiSurface,
    secondary = LumiBlueLight,
    onSecondary = LumiBlue,
    background = LumiBackground,
    onBackground = LumiText,
    surface = LumiSurface,
    onSurface = LumiText
)

@Composable
fun LumiControlRGBTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LumiColorScheme,
        typography = Typography,
        content = content
    )
}