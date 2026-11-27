package cl.duoc.pizzeriaapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Tomate80,
    onPrimary = SobreTomateContenedor40,
    primaryContainer = TomateContenedor80,
    onPrimaryContainer = SobreTomateContenedor80,
    secondary = Albahaca80,
    tertiary = Queso80,
    background = Masa80,
    onBackground = Tinta80,
    surface = Masa80,
    onSurface = Tinta80
)

private val LightColorScheme = lightColorScheme(
    primary = Tomate40,
    primaryContainer = TomateContenedor40,
    onPrimaryContainer = SobreTomateContenedor40,
    secondary = Albahaca40,
    tertiary = Queso40,
    background = Masa40,
    onBackground = Tinta40,
    surface = Masa40,
    onSurface = Tinta40
)

@Composable
fun PizzeriaAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
