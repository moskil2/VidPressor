package compress.joshattic.us.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import compress.joshattic.us.ui.icons.Movie
import compress.joshattic.us.ui.icons.MusicNote
import androidx.compose.material.icons.filled.Search
import compress.joshattic.us.ui.icons.Tune
import compress.joshattic.us.ui.icons.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import compress.joshattic.us.R
import compress.joshattic.us.ui.components.VidMenuCard
import compress.joshattic.us.ui.components.VidSettingsHeader
import compress.joshattic.us.ui.components.vidMenuBackground
import compress.joshattic.us.model.CompressorUiState
import compress.joshattic.us.model.SearchableSetting
import compress.joshattic.us.model.filterSearchableSettings
import compress.joshattic.us.model.rememberSearchableSettings
import compress.joshattic.us.ui.theme.getCategoryBadgeColors
import compress.joshattic.us.ui.components.VidColors
import compress.joshattic.us.ui.components.VidIcons
import compress.joshattic.us.utils.scaleOnPress

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: CompressorUiState,
    onBack: () -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToDisplay: () -> Unit,
    onNavigateToPresets: () -> Unit,
    onNavigateToVideo: () -> Unit,
    onNavigateToAudio: () -> Unit
) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchQuery by remember { mutableStateOf("") }

    val displayTitle = stringResource(R.string.general_settings_title)
    val presetsTitle = stringResource(R.string.tab_presets)
    val videoTitle = stringResource(R.string.tab_video)
    val audioTitle = stringResource(R.string.tab_audio)

    // No title and no search: just the back button and the four categories, in the hamburger menu's style.
    Scaffold(
        modifier = Modifier.vidMenuBackground(),
        containerColor = Color.Transparent,
        topBar = { VidSettingsHeader(title = null, onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // First: dark / light look.
            AppearanceCard(dark = state.darkMode, onSetDarkMode = onSetDarkMode, haptics = haptics)
            Spacer(modifier = Modifier.height(7.dp))

            run {
                val generalAndPresets = listOf(
                    SearchableSetting(
                        title = displayTitle,
                        description = stringResource(R.string.category_display_subtitle),
                        categoryName = displayTitle,
                        categoryId = "display",
                        icon = VidIcons.Sliders,
                        onClick = onNavigateToDisplay
                    ),
                    SearchableSetting(
                        title = presetsTitle,
                        description = stringResource(R.string.category_presets_subtitle),
                        categoryName = presetsTitle,
                        categoryId = "presets",
                        icon = VidIcons.Bookmark,
                        onClick = onNavigateToPresets
                    )
                )

                val videoAndAudio = listOf(
                    SearchableSetting(
                        title = videoTitle,
                        description = stringResource(R.string.category_video_subtitle),
                        categoryName = videoTitle,
                        categoryId = "video",
                        icon = VidIcons.Film,
                        onClick = onNavigateToVideo
                    ),
                    SearchableSetting(
                        title = audioTitle,
                        description = stringResource(R.string.category_audio_subtitle),
                        categoryName = audioTitle,
                        categoryId = "audio",
                        icon = VidIcons.Wave,
                        onClick = onNavigateToAudio
                    )
                )

                (generalAndPresets + videoAndAudio).forEach { category ->
                    CategoryCard(category = category, haptics = haptics)
                    Spacer(modifier = Modifier.height(7.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** Dark / light choice: same card as the categories, with a two-option switch on the right. */
@Composable
private fun AppearanceCard(
    dark: Boolean,
    onSetDarkMode: (Boolean) -> Unit,
    haptics: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = VidMenuCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(VidColors.SoftBadge),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageVector = VidIcons.Moon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = stringResource(R.string.appearance_title),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(3.dp)
            ) {
                AppearanceOption(stringResource(R.string.appearance_dark), selected = dark) {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onSetDarkMode(true)
                }
                AppearanceOption(stringResource(R.string.appearance_light), selected = !dark) {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    onSetDarkMode(false)
                }
            }
        }
    }
}

/** One option of the dark / light switch: orange gradient when chosen. */
@Composable
private fun AppearanceOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .then(if (selected) Modifier.background(Brush.linearGradient(VidColors.Gradient), shape) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color(0xFF1A0F06) else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/** One settings category: gradient line icon on a soft orange square, title, description, chevron. */
@Composable
private fun CategoryCard(
    category: SearchableSetting,
    haptics: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = VidMenuCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    category.onClick()
                }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(VidColors.SoftBadge),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageVector = category.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = VidIcons.Chevron,
                contentDescription = null,
                tint = VidColors.Orange,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
