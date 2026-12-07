package compress.joshattic.us.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import compress.joshattic.us.ui.icons.ExpandLess
import compress.joshattic.us.ui.icons.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R
import compress.joshattic.us.model.CompressorUiState
import compress.joshattic.us.model.QualityPreset
import compress.joshattic.us.model.QueueItem
import compress.joshattic.us.model.getLocalizedLabel
import compress.joshattic.us.model.QueueStatus
import compress.joshattic.us.ui.components.VideoThumbnail
import compress.joshattic.us.utils.formatFileSize

@Composable
fun QueueScreen(
    items: List<QueueItem>,
    onOpen: (QueueItem) -> Unit,
    onCancel: (QueueItem) -> Unit,
    onRemove: (QueueItem) -> Unit,
    onShare: (QueueItem) -> Unit,
    onSave: (QueueItem) -> Unit,
    onAddVideos: () -> Unit,
    onClearFinished: () -> Unit,
    settings: CompressorUiState,
    onPreset: (QueueItem, QualityPreset) -> Unit,
    onTargetSize: (QueueItem, Float) -> Unit,
    onEnqueue: (QueueItem) -> Unit,
    onToggleChecked: (QueueItem) -> Unit,
    onToggleExpanded: (QueueItem) -> Unit,
    onBatchPreset: (QualityPreset) -> Unit,
    onBatchTargetSize: (Float) -> Unit,
    onStartChecked: () -> Unit,
    onToggleAll: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val hasFinished = items.any {
        it.status == QueueStatus.DONE || it.status == QueueStatus.FAILED || it.status == QueueStatus.CANCELLED
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (items.any { it.status == QueueStatus.DRAFT }) {
            BatchBar(
                settings = settings,
                hasChecked = items.any { it.checked && it.status == QueueStatus.DRAFT },
                allChecked = items.filter { it.status == QueueStatus.DRAFT }.all { it.checked },
                onBatchPreset = onBatchPreset,
                onBatchTargetSize = onBatchTargetSize,
                onStartChecked = onStartChecked,
                onToggleAll = onToggleAll
            )
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(items, key = { it.id }) { item ->
                QueueItemCard(
                    item = item,
                    onOpen = { onOpen(item) },
                    onCancel = { onCancel(item) },
                    onRemove = { onRemove(item) },
                    onShare = { onShare(item) },
                    onSave = { onSave(item) },
                    settings = settings,
                    onPreset = { onPreset(item, it) },
                    onTargetSize = { onTargetSize(item, it) },
                    onEnqueue = { onEnqueue(item) },
                    onToggleChecked = { onToggleChecked(item) },
                    onToggleExpanded = { onToggleExpanded(item) }
                )
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasFinished) {
                TextButton(onClick = onClearFinished) {
                    Text(stringResource(R.string.queue_clear_finished), fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAddVideos()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.queue_add_videos), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QueueItemCard(
    item: QueueItem,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    settings: CompressorUiState,
    onPreset: (QualityPreset) -> Unit,
    onTargetSize: (Float) -> Unit,
    onEnqueue: () -> Unit,
    onToggleChecked: () -> Unit,
    onToggleExpanded: () -> Unit
) {
    val isDraft = item.status == QueueStatus.DRAFT
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDraft) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(
                start = if (isDraft) 4.dp else 16.dp,
                end = 8.dp,
                top = if (isDraft) 4.dp else 12.dp,
                bottom = if (isDraft) 4.dp else 12.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isDraft) {
                    Checkbox(checked = item.checked, onCheckedChange = { onToggleChecked() })
                }
                // Tapping the file name opens the full settings screen for drafts.
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = isDraft, onClick = onOpen),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VideoThumbnail(uri = item.uri, modifier = Modifier.padding(end = 12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name ?: item.uri.lastPathSegment ?: "",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusText(item),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.status == QueueStatus.FAILED) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isDraft) {
                    IconButton(onClick = onToggleExpanded) {
                        Icon(
                            if (item.expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = stringResource(
                                if (item.expanded) R.string.queue_collapse else R.string.queue_expand
                            )
                        )
                    }
                }
                if (item.status == QueueStatus.COMPRESSING) {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.queue_cancel))
                    }
                } else {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.queue_remove))
                    }
                }
            }

            if (isDraft && item.expanded && item.config != null) {
                DraftQuickSettings(
                    config = item.config,
                    settings = settings,
                    onPreset = onPreset,
                    onTargetSize = onTargetSize,
                    onEnqueue = onEnqueue
                )
            }

            if (item.status == QueueStatus.COMPRESSING) {
                LinearProgressIndicator(
                    progress = { item.progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, end = 8.dp)
                )
            }

            if (item.status == QueueStatus.FAILED && item.error != null) {
                Text(
                    text = item.error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, end = 8.dp)
                )
            }

            if (item.status == QueueStatus.DONE) {
                val note = when {
                    item.isSaving -> stringResource(R.string.queue_saving)
                    item.saved -> stringResource(R.string.queue_saved)
                    item.saveError != null -> item.saveError
                    item.isLargerThanOriginal -> stringResource(R.string.queue_larger_than_original)
                    else -> null
                }
                if (note != null) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onShare) {
                        Text(stringResource(R.string.queue_share), fontWeight = FontWeight.Bold)
                    }
                    if (!item.saved && !item.isSaving) {
                        TextButton(onClick = onSave) {
                            Text(stringResource(R.string.queue_save), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** Quality and size dropdowns applied to the checked files, plus "Start all" for them. */
@Composable
private fun BatchBar(
    settings: CompressorUiState,
    hasChecked: Boolean,
    allChecked: Boolean,
    onBatchPreset: (QualityPreset) -> Unit,
    onBatchTargetSize: (Float) -> Unit,
    onStartChecked: () -> Unit,
    onToggleAll: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var qualityOpen by remember { mutableStateOf(false) }
    var sizeOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(start = 8.dp, end = 20.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onToggleAll),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = allChecked, onCheckedChange = { onToggleAll() })
            Text(stringResource(R.string.queue_select_all), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }

        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = { qualityOpen = true },
                enabled = hasChecked,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            ) {
                Text(
                    stringResource(R.string.queue_batch_quality),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = qualityOpen, onDismissRequest = { qualityOpen = false }) {
                listOf(
                    QualityPreset.HIGH to (settings.highPresetConfig.label ?: stringResource(R.string.preset_high)),
                    QualityPreset.MEDIUM to (settings.mediumPresetConfig.label ?: stringResource(R.string.preset_medium)),
                    QualityPreset.LOW to (settings.lowPresetConfig.label ?: stringResource(R.string.preset_low))
                ).forEach { (preset, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            qualityOpen = false
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBatchPreset(preset)
                        }
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = { sizeOpen = true },
                enabled = hasChecked && settings.targetSizePresets.isNotEmpty(),
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
            ) {
                Text(
                    stringResource(R.string.queue_batch_size),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = sizeOpen, onDismissRequest = { sizeOpen = false }) {
                val unitGb = stringResource(R.string.unit_gb)
                val unitMb = stringResource(R.string.unit_mb)
                val unitKb = stringResource(R.string.unit_kb)
                settings.targetSizePresets.forEach { preset ->
                    val formattedSize = when {
                        preset.sizeMb >= 1024f -> "${(preset.sizeMb / 1024f).toInt()} $unitGb"
                        preset.sizeMb < 1f -> "${(preset.sizeMb * 1024f).toInt()} $unitKb"
                        else -> "${preset.sizeMb.toInt()} $unitMb"
                    }
                    DropdownMenuItem(
                        text = { Text("$formattedSize · ${preset.getLocalizedLabel()}") },
                        onClick = {
                            sizeOpen = false
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBatchTargetSize(preset.sizeMb)
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onStartChecked()
            },
            enabled = hasChecked,
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Text(stringResource(R.string.queue_start_all), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

/** Quality and target size chips plus "Add to Queue", so a file can be queued without the settings screen. */
@Composable
private fun DraftQuickSettings(
    config: CompressorUiState,
    settings: CompressorUiState,
    onPreset: (QualityPreset) -> Unit,
    onTargetSize: (Float) -> Unit,
    onEnqueue: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val originalMb = config.originalSize / (1024f * 1024f)
    val estimatedMb = maxOf(config.targetSizeMb, config.minimumSizeMb)
    val isLarger = originalMb > 0 && estimatedMb > (originalMb + 0.01f)

    val qualityPresets = listOf(
        QualityPreset.HIGH to (settings.highPresetConfig.label ?: stringResource(R.string.preset_high)),
        QualityPreset.MEDIUM to (settings.mediumPresetConfig.label ?: stringResource(R.string.preset_medium)),
        QualityPreset.LOW to (settings.lowPresetConfig.label ?: stringResource(R.string.preset_low))
    )
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        qualityPresets.forEach { (preset, label) ->
            FilterChip(
                selected = config.activePreset == preset,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPreset(preset)
                },
                label = { Text(label, fontWeight = FontWeight.Bold) }
            )
        }
    }

    val sizePresets = settings.targetSizePresets.filter { it.sizeMb < originalMb }
    if (settings.showTargetSizePreset && sizePresets.isNotEmpty()) {
        val unitGb = stringResource(R.string.unit_gb)
        val unitMb = stringResource(R.string.unit_mb)
        val unitKb = stringResource(R.string.unit_kb)
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sizePresets.forEach { preset ->
                val formattedSize = when {
                    preset.sizeMb >= 1024f -> "${(preset.sizeMb / 1024f).toInt()} $unitGb"
                    preset.sizeMb < 1f -> "${(preset.sizeMb * 1024f).toInt()} $unitKb"
                    else -> "${preset.sizeMb.toInt()} $unitMb"
                }
                FilterChip(
                    selected = config.activePreset == QualityPreset.CUSTOM && config.targetSizeMb == preset.sizeMb,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTargetSize(preset.sizeMb)
                    },
                    label = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(formattedSize, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(preset.getLocalizedLabel(), style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }

    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onEnqueue()
        },
        enabled = !isLarger,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)
            .height(36.dp)
    ) {
        Text(stringResource(R.string.add_to_queue), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun statusText(item: QueueItem): String = when (item.status) {
    QueueStatus.DRAFT -> stringResource(
        R.string.queue_estimate,
        formatFileSize(item.originalSize),
        formatFileSize((item.estimatedMb * 1024f * 1024f).toLong())
    )
    QueueStatus.QUEUED -> stringResource(R.string.queue_status_queued)
    QueueStatus.COMPRESSING -> stringResource(R.string.queue_status_compressing, (item.progress * 100).toInt().coerceIn(0, 100))
    QueueStatus.DONE -> stringResource(R.string.queue_status_done, formatFileSize(item.originalSize), formatFileSize(item.outputSize))
    QueueStatus.FAILED -> stringResource(R.string.queue_status_failed)
    QueueStatus.CANCELLED -> stringResource(R.string.queue_status_cancelled)
}

/** Compact strip shown above the editor while other files are waiting or compressing. */
@Composable
fun QueueSummaryBar(items: List<QueueItem>, onClick: () -> Unit) {
    val active = items.count { it.isActive }
    if (active == 0) return
    val current = items.firstOrNull { it.status == QueueStatus.COMPRESSING }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.queue_summary_bar, active),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.queue_back_to_list),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            if (current != null) {
                LinearProgressIndicator(
                    progress = { current.progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
        }
    }
}
