package compress.joshattic.us.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R
import compress.joshattic.us.ui.components.VidColors

/** Start screen as in the approved mockup: big orange "+" tile, hint, storage saved. */
@Composable
fun EmptyScreen(
    totalSaved: String,
    showStorageSaved: Boolean = true,
    onPick: () -> Unit,
    onOpenHistory: () -> Unit = {}
) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val tileShape = RoundedCornerShape(34.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .shadow(28.dp, tileShape, ambientColor = VidColors.Red, spotColor = VidColors.Red)
                    .clip(tileShape)
                    .background(Brush.linearGradient(VidColors.Gradient))
                    .clickable {
                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onPick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_video_desc),
                    tint = Color(0xFF1A0F06),
                    modifier = Modifier.size(58.dp)
                )
            }
            Text(
                stringResource(R.string.select_videos),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showStorageSaved && totalSaved != "0.0 MB" && totalSaved != "0 MB") {
                val full = stringResource(R.string.total_saved, totalSaved)
                val at = full.indexOf(totalSaved)
                Text(
                    text = buildAnnotatedString {
                        if (at < 0) append(full) else {
                            append(full.substring(0, at))
                            withStyle(SpanStyle(color = VidColors.AccentText, fontWeight = FontWeight.SemiBold)) { append(totalSaved) }
                            append(full.substring(at + totalSaved.length))
                        }
                    },
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    color = compress.joshattic.us.ui.theme.VidPalette.text3
                )
            }
        }
        // History of finished compressions, at the bottom of the main screen, coloured like the "+" tile.
        val historyShape = RoundedCornerShape(50)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .height(56.dp)
                .shadow(18.dp, historyShape, ambientColor = VidColors.Red, spotColor = VidColors.Red)
                .clip(historyShape)
                .background(Brush.linearGradient(VidColors.Gradient))
                .clickable {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onOpenHistory()
                }
                .padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                compress.joshattic.us.ui.components.VidIcons.History,
                contentDescription = null,
                tint = Color(0xFF1A0F06),
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.history_button),
                color = Color(0xFF1A0F06),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
