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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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

/** VidPressor dark look (OnlyMusic palette, orange accent from the icon), no wallpaper colours. */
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

/** VidPressor light look: the same palette and orange accent, light backgrounds and cards, black text. */
private val VidPressorLightColorScheme = lightColorScheme(
    primary                 = Color(0xFFFF9A1F),
    onPrimary               = Color(0xFF1A0F06),
    primaryContainer        = Color(0xFFFFE2C4),
    onPrimaryContainer      = Color(0xFF4A2A10),
    inversePrimary          = Color(0xFFFFB067),
    secondary               = Color(0xFFB85A00),
    onSecondary             = Color(0xFFFFFFFF),
    secondaryContainer      = Color(0xFFFFE9D6),
    onSecondaryContainer    = Color(0xFF3A2418),
    tertiary                = Color(0xFF8C6D00),
    onTertiary              = Color(0xFFFFFFFF),
    tertiaryContainer       = Color(0xFFFFF1C2),
    onTertiaryContainer     = Color(0xFF3D3010),
    background              = Color(0xFFF7F2F8),
    onBackground            = Color(0xFF0C0810),
    surface                 = Color(0xFFF7F2F8),
    onSurface               = Color(0xFF0C0810),
    surfaceVariant          = Color(0xFFEDE4F0),
    onSurfaceVariant        = Color(0xFF4A3F55),
    surfaceTint             = Color(0xFFFF9A1F),
    inverseSurface          = Color(0xFF1A1120),
    inverseOnSurface        = Color(0xFFF0EAF2),
    outline                 = Color(0xFF8A7C94),
    outlineVariant          = Color(0xFFDDD2E2),
    surfaceBright           = Color(0xFFFFFFFF),
    surfaceDim              = Color(0xFFE3DAE6),
    surfaceContainerLowest  = Color(0xFFFFFFFF),
    surfaceContainerLow     = Color(0xFFFBF7FC),
    surfaceContainer        = Color(0xFFF3EDF5),
    surfaceContainerHigh    = Color(0xFFEDE4F0),
    surfaceContainerHighest = Color(0xFFE6DCEA),
)

/** True when the app shows the dark look. Set by [CompressorTheme] from the user's choice in Settings. */
val LocalVidDark = staticCompositionLocalOf { true }

/** Colours drawn outside the Material scheme (menu, settings, round buttons), one value per look. */
object VidPalette {
    private val dark: Boolean @Composable get() = LocalVidDark.current
    /** Main text: white in dark, black in light. */
    val text: Color @Composable get() = if (dark) Color(0xFFF0EAF2) else Color(0xFF0C0810)
    val text2: Color @Composable get() = if (dark) Color(0xFFB9AEC4) else Color(0xFF4A3F55)
    val text3: Color @Composable get() = if (dark) Color(0xFF9C90A8) else Color(0xFF6A5C74)
    /** Menu and settings cards (slightly see-through over the menu background). */
    val card: Color @Composable get() = if (dark) Color(0xD91A1120) else Color(0xD9FFFFFF)
    val line: Color @Composable get() = if (dark) Color(0xFF2E2236) else Color(0xFFE6DCEA)
    /** Dimmed screen behind the side menu. */
    val scrim: Color @Composable get() = if (dark) Color(0xAD08040A) else Color(0x6608040A)
    /** Base gradient of the menu and settings background (the orange glows are the same in both looks). */
    val menuBase: List<Color> @Composable get() = if (dark)
        listOf(Color(0xFF1E1218), Color(0xFF22100F), Color(0xFF2A1210))
    else
        listOf(Color(0xFFFFF7F0), Color(0xFFFFF1E8), Color(0xFFFFEADF))
    /** Round buttons (hamburger, gear, back). */
    val roundButton: List<Color> @Composable get() = if (dark)
        listOf(Color(0xFF2E1F3A), Color(0xFF180F20))
    else
        listOf(Color(0xFFFFFFFF), Color(0xFFEDE4F0))
    /** Orange text (values, links): lighter orange in dark, deeper orange in light so it stays readable. */
    val accentText: Color @Composable get() = if (dark) Color(0xFFFFB067) else Color(0xFFB85A00)
    /** Yellow warning text and icons: the given colour in dark, a deeper yellow in light so it stays readable. */
    @Composable
    fun warning(darkColor: Color): Color = if (dark) darkColor else Color(0xFF9A6B00)
}

@Composable
fun CompressorTheme(
    dark: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalVidDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) VidPressorColorScheme else VidPressorLightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
