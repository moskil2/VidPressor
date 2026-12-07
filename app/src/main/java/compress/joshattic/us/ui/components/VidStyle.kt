package compress.joshattic.us.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R
import compress.joshattic.us.ui.theme.MenuTypography
import compress.joshattic.us.ui.theme.VidPalette

/** Card colour of the hamburger menu (slightly see-through over the menu background), dark or light. */
val VidMenuCard: Color @Composable get() = VidPalette.card

/** Background of the hamburger menu: brown-orange gradient (dark) or peach gradient (light) with two soft orange glows. */
@Composable
fun Modifier.vidMenuBackground(): Modifier {
    val base = VidPalette.menuBase
    return drawBehind {
        drawRect(Brush.verticalGradient(base))
        drawRect(Brush.radialGradient(listOf(Color(0x47FF9A1F), Color.Transparent), Offset(size.width * 0.2f, size.height * 0.12f), size.width * 0.9f))
        drawRect(Brush.radialGradient(listOf(Color(0x33FF5A1F), Color.Transparent), Offset(size.width * 0.8f, size.height * 0.92f), size.width))
    }
}

/** Settings screens use the menu's text sizes. */
@Composable
fun VidMenuStyle(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MenuTypography,
        content = content
    )
}

/** Round dark button (hamburger, gear, back), like OnlyMusic. */
@Composable
fun VidRoundButton(
    icon: ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    VidRoundButton(modifier = modifier, onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = VidPalette.text,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** The same round button with any content inside (e.g. the language flag). */
@Composable
fun VidRoundButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val fill = VidPalette.roundButton
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .shadow(10.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(CircleShape)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = fill,
                        center = Offset(size.width * 0.35f, size.height * 0.30f),
                        radius = size.width * 0.8f
                    )
                )
            }
    ) {
        content()
    }
}

/** Header of the settings screens: round back button and, on sub-screens, the title. */
@Composable
fun VidSettingsHeader(title: String?, onBack: () -> Unit) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VidRoundButton(VidIcons.Back, stringResource(R.string.back)) {
            haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            onBack()
        }
        if (title != null) {
            Spacer(Modifier.width(12.dp))
            Text(title, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = VidPalette.text)
        }
    }
}
