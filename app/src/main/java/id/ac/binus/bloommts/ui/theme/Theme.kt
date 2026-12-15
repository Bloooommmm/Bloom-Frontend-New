package id.ac.binus.bloommts.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Pink,
    onPrimary = Surface,

    secondary = Mint,
    onSecondary = Surface,

    tertiary = PinkDark,
    onTertiary = Surface,

    background = Surface,
    onBackground = TextPrimary,

    surface = Surface,
    onSurface = TextPrimary,

    surfaceVariant = PinkLight,
    onSurfaceVariant = TextSecondary,

    outline = Border,
    outlineVariant = Disabled,

    error = PinkDark,
    onError = Surface
)

@Composable
fun BloomMTSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}