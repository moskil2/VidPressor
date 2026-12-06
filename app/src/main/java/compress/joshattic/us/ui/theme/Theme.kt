package compress.joshattic.us.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary                = A16BadgeAppGreen,
    onPrimary              = CompressorDarkGreenBackground,
    primaryContainer       = CompressorDarkPrimaryContainer,
    onPrimaryContainer     = CompressorDarkOnPrimaryContainer,
    secondary              = CompressorDarkSecondary,
    onSecondary            = CompressorDarkOnSecondary,
    secondaryContainer     = CompressorDarkSecondaryContainer,
    onSecondaryContainer   = CompressorDarkOnSecondaryContainer,
    tertiary               = CompressorDarkTertiary,
    onTertiary             = CompressorDarkOnTertiary,
    tertiaryContainer      = CompressorDarkTertiaryContainer,
    onTertiaryContainer    = CompressorDarkOnTertiaryContainer,
    background             = CompressorDarkGreenBackground,
    surface                = CompressorDarkGreenSurface,
    surfaceContainer       = CompressorDarkGreenSurfaceContainer,
    surfaceContainerHigh   = CompressorDarkGreenSurfaceContainerHigh,
    surfaceContainerHighest= CompressorDarkGreenSurfaceContainerHighest,
    surfaceContainerLow    = CompressorDarkGreenSurfaceContainerLow,
    onBackground           = CompressorDarkGreenOnSurface,
    onSurface              = CompressorDarkGreenOnSurface,
    onSurfaceVariant       = CompressorDarkGreenOnSurfaceVariant,
    outline                = CompressorDarkGreenOutline,
    outlineVariant         = CompressorDarkGreenOutlineVariant,
    surfaceTint            = A16BadgeAppGreen,
)

private val LightColorScheme = lightColorScheme(
    primary                = A16BadgeAppGreen,
    onPrimary              = A16BadgeAppGreenOnBadge,
    primaryContainer       = CompressorLightPrimaryContainer,
    onPrimaryContainer     = CompressorLightOnPrimaryContainer,
    secondary              = CompressorLightSecondary,
    onSecondary            = CompressorLightOnSecondary,
    secondaryContainer     = CompressorLightSecondaryContainer,
    onSecondaryContainer   = CompressorLightOnSecondaryContainer,
    tertiary               = CompressorLightTertiary,
    onTertiary             = CompressorLightOnTertiary,
    tertiaryContainer      = CompressorLightTertiaryContainer,
    onTertiaryContainer    = CompressorLightOnTertiaryContainer,
    background             = CompressorLightGreenBackground,
    surface                = CompressorLightGreenSurface,
    surfaceContainer       = CompressorLightGreenSurfaceContainer,
    surfaceContainerHigh   = CompressorLightGreenSurfaceContainerHigh,
    surfaceContainerHighest= CompressorLightGreenSurfaceContainerHighest,
    surfaceContainerLow    = CompressorLightGreenSurfaceContainerLow,
    onBackground           = CompressorLightGreenOnSurface,
    onSurface              = CompressorLightGreenOnSurface,
    onSurfaceVariant       = CompressorLightGreenOnSurfaceVariant,
    outline                = CompressorLightGreenOutline,
    outlineVariant         = CompressorLightGreenOutlineVariant,
    surfaceTint            = A16BadgeAppGreen,
)

/** VidPressor: one fixed dark look (OnlyMusic palette, orange accent from the icon), no wallpaper colours, no light mode. */
private val VidPressorColorScheme = darkColorScheme(
    primary                 = Color(0xFFFF9A1F),
    onPrimary               = Color(0xFF1A0F06),
    primaryContainer        = Color(0xFF4A2A10),
    onPrimaryContainer      = Color(0xFFFFD9B0),
    inversePrimary          = Color(0xFFB85A00),
    secondary               = Color(0xFFFFB067),
    onSecondary             = Color(0xFF1A0F06),
    secondaryContainer      = Color(0xFF3A2418),
    onSecondaryContainer    = Color(0xFFFFDCC0),
    tertiary                = Color(0xFFFFD21E),
    onTertiary              = Color(0xFF1A0F06),
    tertiaryContainer       = Color(0xFF3D3010),
    onTertiaryContainer     = Color(0xFFFFE9A6),
    background              = Color(0xFF0C0810),
    onBackground            = Color(0xFFF0EAF2),
    surface                 = Color(0xFF0C0810),
    onSurface               = Color(0xFFF0EAF2),
    surfaceVariant          = Color(0xFF22162A),
    onSurfaceVariant        = Color(0xFFB9AEC4),
    surfaceTint             = Color(0xFFFF9A1F),
    inverseSurface          = Color(0xFFF0EAF2),
    inverseOnSurface        = Color(0xFF1A1120),
    outline                 = Color(0xFF6A5C74),
    outlineVariant          = Color(0xFF2E2236),
    surfaceBright           = Color(0xFF2A1E33),
    surfaceDim              = Color(0xFF0C0810),
    surfaceContainerLowest  = Color(0xFF08050B),
    surfaceContainerLow     = Color(0xFF140D18),
    surfaceContainer        = Color(0xFF1A1120),
    surfaceContainerHigh    = Color(0xFF22162A),
    surfaceContainerHighest = Color(0xFF2A1E33),
)

@Composable
fun CompressorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VidPressorColorScheme,
        typography = Typography,
        content = content
    )
}
