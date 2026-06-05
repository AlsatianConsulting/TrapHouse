package dev.alsatianconsulting.traphouse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary          = EmberPrimary,
    onPrimary        = WarmInk700,
    secondary        = EmberSoft,
    onSecondary      = WarmInk700,
    tertiary         = EmberHover,
    onTertiary       = WarmInk700,
    background       = WarmInk900,
    onBackground     = WarmCream100,
    surface          = WarmInk800,
    onSurface        = WarmCream100,
    surfaceVariant   = WarmInk600,
    onSurfaceVariant = WarmCreamMute,
    error            = BrandError,
    onError          = WarmCream100,
)

@Composable
fun TrapHouseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = TrapHouseTypography,
        content = content
    )
}
