package compress.joshattic.us.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R
import compress.joshattic.us.ui.theme.VidPalette
import compress.joshattic.us.utils.AppLanguage

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Round button with the current language's flag (left of the gear). Opens the list of the 20 languages; the current one is ticked. */
@Composable
fun VidLanguageButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var open by remember { mutableStateOf(false) }
    val current = AppLanguage.currentTag(context)
    val currentFlag = AppLanguage.all.first { it.tag == current }.flag
    val description = stringResource(R.string.language_content_desc)

    Box(modifier) {
        // Flag of the current language's country (system emoji), e.g. Polish -> PL flag.
        VidRoundButton(
            modifier = Modifier.semantics { contentDescription = description },
            onClick = {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                open = true
            }
        ) {
            Text(currentFlag, fontSize = 22.sp, modifier = Modifier.clearAndSetSemantics {})
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            AppLanguage.all.forEach { lang ->
                val selected = lang.tag == current
                DropdownMenuItem(
                    // Compact rows (default is 48 dp) so the 20 languages need less scrolling.
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    leadingIcon = {
                        Text(lang.flag, fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics {})
                    },
                    text = {
                        Text(
                            lang.name,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) VidPalette.accentText else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = {
                        if (selected) {
                            Icon(Icons.Default.Check, null, tint = VidPalette.accentText, modifier = Modifier.size(18.dp))
                        } else {
                            Spacer(Modifier.width(18.dp))
                        }
                    },
                    onClick = {
                        open = false
                        if (!selected) context.findActivity()?.let { AppLanguage.set(it, lang.tag) }
                    }
                )
            }
        }
    }
}
