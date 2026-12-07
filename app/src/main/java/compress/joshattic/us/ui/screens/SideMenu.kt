package compress.joshattic.us.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.BuildConfig
import compress.joshattic.us.R
import compress.joshattic.us.ui.components.VidColors
import compress.joshattic.us.ui.components.VidIcons
import compress.joshattic.us.ui.components.vidMenuBackground
import compress.joshattic.us.ui.theme.VidPalette

private const val CONTACT_EMAIL = "tomasz.pieczara@gazeta.pl"
private const val WEBSITE = "spotrobotics.app"
private const val SUPPORT_FORM_URL = "https://spotrobotics.app/support/"
private const val PRIVACY_URL = "https://spotrobotics.app/vidpressor/privacy.html"

// Menu colours (OnlyMusic look), dark or light as chosen in Settings.
private val MenuText: Color @Composable get() = VidPalette.text
private val MenuText2: Color @Composable get() = VidPalette.text2
private val MenuText3: Color @Composable get() = VidPalette.text3
private val MenuCard: Color @Composable get() = VidPalette.card
private val MenuLine: Color @Composable get() = VidPalette.line

/** "Vid" + "Pressor" with the orange gradient from the icon. */
@Composable
fun VidWordmark(size: TextUnit, modifier: Modifier = Modifier, color: Color = MenuText) {
    // Always "Vid" + "Pressor" left to right, also in right-to-left languages (Arabic).
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Row(modifier) {
        Text("Vid", fontSize = size, fontWeight = FontWeight.SemiBold, color = color)
        Text(
            "Pressor",
            style = TextStyle(
                fontSize = size,
                fontWeight = FontWeight.SemiBold,
                brush = Brush.horizontalGradient(listOf(VidColors.Yellow, VidColors.Red))
            )
        )
    }
    }
}

/** Side menu opened by the hamburger: app data, links, legal texts, device info and licenses. */
@Composable
fun SideMenu(
    open: Boolean,
    onDismiss: () -> Unit,
    onCloseApp: () -> Unit,
    onOpenDeviceInfo: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    val progress by animateFloatAsState(if (open) 1f else 0f, tween(220), label = "sideMenu")
    if (progress == 0f) return
    BackHandler(enabled = open, onBack = onDismiss)
    val context = LocalContext.current
    val shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress }
                .background(VidPalette.scrim)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
        )
        Column(
            Modifier
                .fillMaxHeight()
                .width(300.dp)
                .graphicsLayer { translationX = -(1f - progress) * size.width }
                .shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(shape)
                .vidMenuBackground()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          ProvideTextStyle(LocalTextStyle.current.copy(lineHeight = 18.sp, letterSpacing = 0.sp)) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(bottom = 9.dp)) {
                Column(Modifier.weight(1f).padding(start = 6.dp)) {
                    VidWordmark(19.sp)
                    Text(stringResource(R.string.app_subtitle), fontSize = 12.sp, color = MenuText3)
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, VidColors.AccentText, RoundedCornerShape(16.dp))
                        .clickable(onClick = onCloseApp)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(VidIcons.Power, null, tint = VidColors.AccentText, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.close_app), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VidColors.AccentText)
                }
            }
            MenuCard {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    VidWordmark(17.sp)
                    Text(stringResource(R.string.created_by, "Tomasz Pieczara"), fontSize = 12.5.sp, color = MenuText2)
                }
            }
            MenuCard {
                Column {
                    ActionRow(VidIcons.Star, stringResource(R.string.rate_app)) { openPlayStore(context) }
                    MenuDivider()
                    ActionRow(VidIcons.Update, stringResource(R.string.check_updates)) { openPlayStore(context) }
                }
            }
            MenuCard {
                Column {
                    InfoRow(stringResource(R.string.version), BuildConfig.VERSION_NAME)
                    MenuDivider()
                    InfoRow(stringResource(R.string.build), BuildConfig.BUILD_STAMP)
                }
            }
            MenuCard {
                Column {
                    InfoRow(stringResource(R.string.contact), "e-mail", VidIcons.Mail) {
                        open(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")))
                    }
                    MenuDivider()
                    InfoRow(stringResource(R.string.website), WEBSITE, VidIcons.Globe) {
                        open(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://$WEBSITE")))
                    }
                }
            }
            ExpandableTile(stringResource(R.string.privacy_policy), stringResource(R.string.privacy_text), stringResource(R.string.full_privacy_policy)) {
                open(context, Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL)))
            }
            ExpandableTile(stringResource(R.string.terms), stringResource(R.string.terms_text))
            ExpandableTile(stringResource(R.string.contact_tile), stringResource(R.string.contact_body), stringResource(R.string.open_support_form)) {
                open(context, Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_FORM_URL)))
            }
            ExpandableTile(stringResource(R.string.copyright), stringResource(R.string.copyright_text))
            NavTile(stringResource(R.string.about_compressor_title), onOpenDeviceInfo)
            NavTile(stringResource(R.string.open_source_licenses), onOpenLicenses)
          }
        }
    }
}

@Composable
private fun MenuCard(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MenuCard)) { content() }
}

@Composable
private fun MenuDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(1.dp).background(MenuLine))
}

@Composable
private fun ActionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), fontSize = 13.5.sp, color = MenuText)
        Icon(VidIcons.Chevron, null, tint = MenuText3, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String, icon: ImageVector? = null, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Image(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(label, Modifier.weight(1f), fontSize = 13.5.sp, color = if (icon != null) MenuText else MenuText2, maxLines = 1)
        Text(value, fontSize = 12.5.sp, color = if (onClick != null) VidColors.AccentText else MenuText2, maxLines = 1)
    }
}

/** A tile that opens another screen. */
@Composable
private fun NavTile(title: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MenuCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = MenuText)
        Icon(VidIcons.Chevron, null, tint = VidColors.Orange, modifier = Modifier.size(16.dp))
    }
}

/** Tap to read: the text, and optionally a link, show only once the tile is opened. */
@Composable
private fun ExpandableTile(title: String, body: String, linkLabel: String? = null, onLink: (() -> Unit)? = null) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MenuCard)
            .clickable { expanded = !expanded }
            .animateContentSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = MenuText)
            Text("+", Modifier.rotate(if (expanded) 45f else 0f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VidColors.Orange)
        }
        if (expanded) {
            Text(body, fontSize = 12.5.sp, color = MenuText2, lineHeight = 19.sp)
            if (linkLabel != null && onLink != null) {
                Text(
                    linkLabel,
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onLink).padding(vertical = 4.dp),
                    fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = VidColors.AccentText,
                )
            }
        }
    }
}

private fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent) }
}

/** Opens VidPressor in the Play Store app, or in the browser when the store app is missing. */
private fun openPlayStore(context: Context) {
    val pkg = context.packageName
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
        setPackage("com.android.vending")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(market) }.onFailure {
        open(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")))
    }
}
