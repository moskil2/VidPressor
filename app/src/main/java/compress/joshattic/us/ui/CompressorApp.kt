package compress.joshattic.us.ui

import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import compress.joshattic.us.ui.components.VidWordmarkSqueezed
import compress.joshattic.us.R
import compress.joshattic.us.model.QueueItem
import compress.joshattic.us.ui.screens.ConfigScreen
import compress.joshattic.us.ui.screens.EmptyScreen
import compress.joshattic.us.ui.screens.QueueScreen
import compress.joshattic.us.ui.screens.QueueSummaryBar
import compress.joshattic.us.ui.screens.SideMenu
import compress.joshattic.us.ui.screens.VidWordmark
import compress.joshattic.us.ui.components.VidIcons
import compress.joshattic.us.ui.components.VidRoundButton
import compress.joshattic.us.ui.components.VidMenuStyle
import compress.joshattic.us.ui.screens.settings.AboutScreen
import compress.joshattic.us.ui.screens.settings.DisplaySettingsScreen
import compress.joshattic.us.ui.screens.settings.LicensesScreen
import compress.joshattic.us.ui.screens.settings.SettingsScreen
import compress.joshattic.us.utils.ExpressiveSpatialSpring
import compress.joshattic.us.viewmodel.CompressorViewModel
import java.io.File
import kotlinx.coroutines.CancellationException

enum class SettingsDestination {
    MAIN, ABOUT, DISPLAY, PRESETS, VIDEO, AUDIO, LICENSES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompressorApp(viewModel: CompressorViewModel) {
    val state by viewModel.uiState.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val context = LocalContext.current
    val window = (context as? ComponentActivity)?.window

    var currentSettingsDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    // Hamburger side menu, and where Back goes from the screens it opens (null = main screen).
    var sideMenuOpen by remember { mutableStateOf(false) }
    var deviceInfoBack by remember { mutableStateOf<SettingsDestination?>(null) }
    var licensesBack by remember { mutableStateOf<SettingsDestination?>(null) }
    // Queue item waiting for a CreateDocument result (manual save on Android 9 and older).
    var pendingSaveItemId by remember { mutableStateOf<Long?>(null) }

    val shareVideoTitle = stringResource(R.string.share_video_title)
    val shareErrorTemplate = stringResource(R.string.share_error)

    DisposableEffect(Unit) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var historyOpen by remember { mutableStateOf(false) }
    val isSettingsOpen = currentSettingsDestination != null
    val canHandleBack = isSettingsOpen || state.selectedUri != null

    // Predictive back gesture progress (0f..1f) for in-app navigation previews.
    var backGestureProgress by remember { mutableFloatStateOf(0f) }
    var backGestureActive by remember { mutableStateOf(false) }
    var backSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    val predictiveBackProgress by animateFloatAsState(
        targetValue = backGestureProgress,
        animationSpec = if (backGestureActive) snap() else ExpressiveSpatialSpring,
        label = "predictiveBackProgress"
    )

    fun performBackNavigation() {
        if (isSettingsOpen) {
            if (currentSettingsDestination == SettingsDestination.MAIN) {
                currentSettingsDestination = null
            } else if (currentSettingsDestination == SettingsDestination.ABOUT) {
                currentSettingsDestination = deviceInfoBack
            } else if (currentSettingsDestination == SettingsDestination.LICENSES) {
                currentSettingsDestination = licensesBack
            } else {
                currentSettingsDestination = SettingsDestination.MAIN
            }
        } else {
            viewModel.closeEditor()
        }
    }

    PredictiveBackHandler(enabled = canHandleBack) { progress ->
        backGestureActive = true
        try {
            progress.collect { backEvent ->
                backSwipeEdge = backEvent.swipeEdge
                backGestureProgress = backEvent.progress
            }
            // Gesture completed — commit navigation.
            backGestureProgress = 0f
            backGestureActive = false
            performBackNavigation()
        } catch (e: CancellationException) {
            // Gesture cancelled — spring back to the original state.
            backGestureActive = false
            backGestureProgress = 0f
            throw e
        }
    }
    
    // Asked once, when videos are first added, so the queue notification can be shown.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    val pickMedia = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addToQueue(context, uris)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun launchPicker() {
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("video/mp4")) { uri ->
        val id = pendingSaveItemId
        pendingSaveItemId = null
        if (uri != null && id != null) {
            viewModel.saveQueueItemToUri(context, id, uri)
        }
    }

    val openDocumentTreeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            viewModel.setCustomOutputFolder(context, uri)
        }
    }
    
    fun shareVideo(uri: Uri?) {
        if (uri == null) return
        try {
            val file = File(uri.path!!)
            val contentUri = FileProvider.getUriForFile(context, context.packageName + ".provider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, shareVideoTitle))
        } catch (e: Exception) {
            Toast.makeText(context, shareErrorTemplate.format(e.message), Toast.LENGTH_SHORT).show()
        }
    }

    fun saveItem(item: QueueItem) {
        val hasCustomLocation = !state.customOutputTreeUri.isNullOrBlank()
        if (hasCustomLocation || android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            viewModel.saveQueueItem(item.id)
        } else {
            pendingSaveItemId = item.id
            createDocumentLauncher.launch(item.outputPath?.let { File(it).name } ?: "CompressedVideo.mp4")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = predictiveBackProgress
                if (p > 0f) {
                    val scale = 1f - (0.08f * p)
                    scaleX = scale
                    scaleY = scale
                    // Slide slightly away from the edge the user swiped from.
                    val direction = if (backSwipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                    translationX = direction * size.width * 0.08f * p
                    alpha = 1f - (0.12f * p)
                    shadowElevation = 8f * p
                    shape = RoundedCornerShape(28.dp * p)
                    clip = p > 0.01f
                }
            }
    ) {
        AnimatedContent(
            targetState = when {
                currentSettingsDestination != null -> "settings"
                else -> "main"
            },
            transitionSpec = {
                if (targetState == "settings") {
                    slideInVertically { h -> h } + fadeIn() togetherWith fadeOut()
                } else {
                    fadeIn() togetherWith slideOutVertically { h -> h }
                }
            },
            label = "TopLevelContent"
        ) { destination ->
            when (destination) {
                "settings" -> VidMenuStyle {
                    AnimatedContent(
                        targetState = currentSettingsDestination,
                        transitionSpec = {
                            if (targetState != SettingsDestination.MAIN) {
                                slideInHorizontally { w -> w } + fadeIn() togetherWith slideOutHorizontally { w -> -w } + fadeOut()
                            } else {
                                slideInHorizontally { w -> -w } + fadeIn() togetherWith slideOutHorizontally { w -> w } + fadeOut()
                            }
                        },
                        label = "SettingsFlow"
                    ) { settingsDest ->
                        when (settingsDest) {
                            SettingsDestination.MAIN -> SettingsScreen(
                                state = state,
                                onBack = { currentSettingsDestination = null },
                                onSetDarkMode = { viewModel.setDarkMode(it) },
                                onNavigateToAbout = {
                                    deviceInfoBack = SettingsDestination.MAIN
                                    currentSettingsDestination = SettingsDestination.ABOUT
                                },
                                onNavigateToDisplay = { currentSettingsDestination = SettingsDestination.DISPLAY },
                                onNavigateToPresets = { currentSettingsDestination = SettingsDestination.PRESETS },
                                onNavigateToVideo = { currentSettingsDestination = SettingsDestination.VIDEO },
                                onNavigateToAudio = { currentSettingsDestination = SettingsDestination.AUDIO }
                            )
                            SettingsDestination.ABOUT -> AboutScreen(
                                state = state,
                                onBack = { currentSettingsDestination = deviceInfoBack },
                                onEnableAllCodecs = { viewModel.enableAllCodecsFeature() },
                                onDisableAllCodecs = { viewModel.disableAllCodecsFeature() },
                                isSoftwareCodec = { viewModel.isSoftwareCodec(it) },
                                onOpenLicenses = {
                                    licensesBack = SettingsDestination.ABOUT
                                    currentSettingsDestination = SettingsDestination.LICENSES
                                },
                                onShowWhatsNew = {}
                            )
                            SettingsDestination.LICENSES -> LicensesScreen(
                                onBack = { currentSettingsDestination = licensesBack }
                            )
                            SettingsDestination.DISPLAY -> DisplaySettingsScreen(
                                state = state,
                                onBack = { currentSettingsDestination = SettingsDestination.MAIN },
                                onToggleAutoSaveToPhotos = { viewModel.toggleAutoSaveToPhotos() },
                                onChangeOutputLocation = {
                                    val initial = state.customOutputTreeUri?.let { Uri.parse(it) }
                                    openDocumentTreeLauncher.launch(initial)
                                },
                                onResetOutputLocation = { viewModel.clearCustomOutputFolder(context) },
                                onToggleShowBitrate = { viewModel.toggleShowBitrate() },
                                onToggleBitrateUnit = { viewModel.toggleBitrateUnit() },
                                onToggleShowStorageSaved = { viewModel.toggleShowStorageSaved() },
                                onToggleShowTargetSizePreset = { viewModel.toggleShowTargetSizePreset() },
                                onUpdateFilenameSegments = { viewModel.updateFilenameSegments(it) },
                                onInsertFilenameTokenAt = { index, key -> viewModel.insertFilenameTokenAt(index, key) },
                                onRemoveFilenameSegmentAt = { viewModel.removeFilenameSegmentAt(it) },
                                onMoveFilenameSegment = { from, to -> viewModel.moveFilenameSegment(from, to) },
                                onResetFilenamePattern = { viewModel.resetFilenamePattern() },
                                previewFileName = viewModel.generatePreviewFileName(state)
                            )
                            SettingsDestination.PRESETS -> compress.joshattic.us.ui.screens.settings.PresetsSettingsScreen(
                                state = state,
                                onBack = { currentSettingsDestination = SettingsDestination.MAIN },
                                onUpdateHighPreset = { viewModel.updateHighPresetConfig(it) },
                                onUpdateMediumPreset = { viewModel.updateMediumPresetConfig(it) },
                                onUpdateLowPreset = { viewModel.updateLowPresetConfig(it) },
                                onResetQualityPresets = { viewModel.resetQualityPresets() },
                                onAddTargetSizePreset = { label, size -> viewModel.addTargetSizePreset(label, size) },
                                onUpdateTargetSizePreset = { id, label, size -> viewModel.updateTargetSizePreset(id, label, size) },
                                onDeleteTargetSizePreset = { id -> viewModel.deleteTargetSizePreset(id) },
                                onResetTargetSizePresets = { viewModel.resetTargetSizePresets() }
                            )
                            SettingsDestination.VIDEO -> compress.joshattic.us.ui.screens.settings.VideoSettingsScreen(
                                state = state,
                                onBack = { currentSettingsDestination = SettingsDestination.MAIN },
                                onUpdateVideoConfig = { viewModel.updateDefaultVideoConfig(it) },
                                onResetVideoConfig = { viewModel.resetDefaultVideoConfig() }
                            )
                            SettingsDestination.AUDIO -> compress.joshattic.us.ui.screens.settings.AudioSettingsScreen(
                                state = state,
                                onBack = { currentSettingsDestination = SettingsDestination.MAIN },
                                onUpdateAudioConfig = { viewModel.updateDefaultAudioConfig(it) },
                                onResetAudioConfig = { viewModel.resetDefaultAudioConfig() }
                            )
                            null -> {}
                        }
                    }
                }
                else -> {
                    Scaffold(
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    VidWordmarkSqueezed(32.5.sp, color = MaterialTheme.colorScheme.onSurface)
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                navigationIcon = {
                                    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
                                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    VidRoundButton(
                                        icon = VidIcons.Menu,
                                        description = stringResource(R.string.menu_content_desc),
                                        modifier = Modifier.padding(start = 6.dp)
                                    ) {
                                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        sideMenuOpen = true
                                    }
                                    // Sun / moon right of the hamburger: switches light and dark directly.
                                    VidRoundButton(
                                        icon = if (state.darkMode) VidIcons.Sun else VidIcons.MoonPlain,
                                        description = stringResource(R.string.theme_toggle_content_desc),
                                        modifier = Modifier.padding(start = 10.dp)
                                    ) {
                                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        viewModel.setDarkMode(!state.darkMode)
                                    }
                                    }
                                },
                                actions = {
                                    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
                                    // Language (flag) left of the gear.
                                    compress.joshattic.us.ui.components.VidLanguageButton(
                                        modifier = Modifier.padding(end = 10.dp)
                                    )
                                    VidRoundButton(
                                        icon = VidIcons.Gear,
                                        description = stringResource(R.string.settings_content_desc),
                                        modifier = Modifier.padding(end = 6.dp)
                                    ) {
                                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        currentSettingsDestination = SettingsDestination.MAIN
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            AnimatedContent(
                                targetState = when {
                                    state.selectedUri != null -> 2
                                    queue.isNotEmpty() -> 1
                                    else -> 0
                                },
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        slideInHorizontally { w -> w } + fadeIn() togetherWith slideOutHorizontally { w -> -w } + fadeOut()
                                    } else {
                                        slideInHorizontally { w -> -w } + fadeIn() togetherWith slideOutHorizontally { w -> w } + fadeOut()
                                    }
                                },
                                label = "FlowContent"
                            ) { index ->
                                when (index) {
                                    0 -> EmptyScreen(
                                        totalSaved = state.formattedTotalSaved,
                                        showStorageSaved = state.showStorageSaved,
                                        onPick = { launchPicker() },
                                        onOpenHistory = { historyOpen = true }
                                    )
                                    1 -> QueueScreen(
                                        items = queue,
                                        onOpen = { viewModel.openQueueItem(context, it.id) },
                                        onCancel = { viewModel.cancelQueueItem(it.id) },
                                        onRemove = { viewModel.removeQueueItem(it.id) },
                                        onShare = { item -> item.outputPath?.let { shareVideo(Uri.fromFile(File(it))) } },
                                        onSave = { saveItem(it) },
                                        onAddVideos = { launchPicker() },
                                        onClearFinished = { viewModel.clearFinishedQueueItems() },
                                        settings = state,
                                        onPreset = { item, preset -> viewModel.applyPresetToQueueItem(item.id, preset) },
                                        onTargetSize = { item, mb -> viewModel.setTargetSizeForQueueItem(item.id, mb) },
                                        onEnqueue = { viewModel.enqueueQueueItem(it.id) },
                                        onToggleChecked = { viewModel.toggleQueueItemChecked(it.id) },
                                        onToggleExpanded = { viewModel.toggleQueueItemExpanded(it.id) },
                                        onBatchPreset = { viewModel.applyPresetToChecked(it) },
                                        onBatchTargetSize = { viewModel.setTargetSizeForChecked(it) },
                                        onStartChecked = { viewModel.startChecked() },
                                        onToggleAll = { viewModel.toggleAllQueueItemsChecked() }
                                    )
                                    else -> ConfigScreen(
                                        state = state,
                                        viewModel = viewModel,
                                        context = context,
                                        header = { QueueSummaryBar(queue) { viewModel.closeEditor() } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // History of finished compressions: whole screen over the main screen.
    androidx.compose.animation.AnimatedVisibility(
        visible = historyOpen && currentSettingsDestination == null,
        enter = slideInVertically { h -> h } + fadeIn(),
        exit = slideOutVertically { h -> h } + fadeOut()
    ) {
        VidMenuStyle {
            compress.joshattic.us.ui.screens.HistoryScreen(onBack = { historyOpen = false })
        }
    }

    SideMenu(
        open = sideMenuOpen && currentSettingsDestination == null,
        onDismiss = { sideMenuOpen = false },
        onCloseApp = { (context as? ComponentActivity)?.finishAndRemoveTask() },
        onOpenDeviceInfo = {
            sideMenuOpen = false
            deviceInfoBack = null
            currentSettingsDestination = SettingsDestination.ABOUT
        },
        onOpenLicenses = {
            sideMenuOpen = false
            licensesBack = null
            currentSettingsDestination = SettingsDestination.LICENSES
        }
    )

}
