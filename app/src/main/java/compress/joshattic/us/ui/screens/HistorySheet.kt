package compress.joshattic.us.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import compress.joshattic.us.ui.icons.ExpandLess
import compress.joshattic.us.ui.icons.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import compress.joshattic.us.R
import compress.joshattic.us.ui.components.VidColors
import compress.joshattic.us.ui.components.VidSettingsHeader
import compress.joshattic.us.ui.components.vidMenuBackground
import compress.joshattic.us.ui.theme.VidPalette
import compress.joshattic.us.utils.CompressionHistory
import compress.joshattic.us.utils.HistoryEntry
import compress.joshattic.us.utils.formatFileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

private fun codecLabel(mime: String): String = when {
    mime.isBlank() -> "-"
    mime.contains("hevc", true) || mime.contains("265") -> "H.265"
    mime.contains("avc", true) || mime.contains("264") -> "H.264"
    mime.contains("av01", true) -> "AV1"
    mime.contains("vp9", true) -> "VP9"
    else -> mime.substringAfter('/').uppercase()
}

private fun durationText(ms: Long): String {
    if (ms <= 0) return "-"
    val total = ((ms + 500) / 1000).coerceAtLeast(1)
    val h = total / 3600; val m = (total % 3600) / 60; val s = total % 60
    return when {
        h > 0 -> "$h h $m min $s s"
        m > 0 -> "$m min $s s"
        else -> "$s s"
    }
}

private fun fpsText(fps: Float): String =
    if (fps <= 0f) "-" else if (fps % 1f < 0.05f || fps % 1f > 0.95f) "${fps.roundToInt()}" else String.format("%.2f", fps)

/**
 * History of finished compressions on the whole screen. Each file is a card: thumbnail, name and
 * "100 MB → 10 MB"; tapping it shows / hides the details (save location, time, settings).
 */
@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    remember { CompressionHistory.load(context); true }
    val entries by CompressionHistory.entries.collectAsState()
    BackHandler(onBack = onBack)
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    Box(
        Modifier
            .fillMaxSize()
            .vidMenuBackground()
            .clickable(enabled = false) {}
    ) {
        Column(Modifier.fillMaxSize()) {
            VidSettingsHeader(title = stringResource(R.string.history_title), onBack = onBack)
            if (entries.isEmpty()) {
                Text(
                    stringResource(R.string.history_empty),
                    fontSize = 15.sp,
                    color = VidPalette.text2,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // Bottom space so the last card is not hidden under the clear button.
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(entries, key = { it.time.toString() + it.name }) { HistoryCard(it) }
                    item { Spacer(Modifier.navigationBarsPadding()) }
                }
            }
        }
        if (entries.isNotEmpty()) {
            // Clear history: bottom-right button, quieter than the orange History button.
            val shape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 18.dp)
                    .height(48.dp)
                    .shadow(10.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(shape)
                    .background(VidPalette.card)
                    .border(1.dp, VidPalette.line, shape)
                    .clickable {
                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        CompressionHistory.clear(context)
                    }
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = VidColors.AccentText, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.history_clear), color = VidPalette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HistoryThumb(path: String?) {
    val bitmap by produceState<Bitmap?>(null, path) {
        value = path?.let { p -> withContext(Dispatchers.IO) { try { BitmapFactory.decodeFile(p) } catch (_: Exception) { null } } }
    }
    Box(
        Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.size(56.dp))
        } else {
            Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, fontSize = 13.sp, color = VidPalette.text3, modifier = Modifier.width(120.dp))
        Text(value, fontSize = 13.sp, color = VidPalette.text, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun HistoryCard(e: HistoryEntry) {
    var expanded by rememberSaveable(e.time) { mutableStateOf(false) }
    val percent = if (e.originalSize > 0) ((e.outputSize - e.originalSize) * 100.0 / e.originalSize).roundToInt() else 0
    val sizes = "${formatFileSize(e.originalSize)} → ${formatFileSize(e.outputSize)}" +
        if (e.originalSize > 0) "  (${if (percent > 0) "+" else ""}$percent%)" else ""

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(VidPalette.card)
            .clickable { expanded = !expanded }
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HistoryThumb(e.thumbPath)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                // Full name with extension, may wrap to two lines.
                Text(e.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VidPalette.text, maxLines = 2)
                Text(sizes, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = VidColors.AccentText)
            }
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = stringResource(if (expanded) R.string.queue_collapse else R.string.queue_expand),
                tint = VidPalette.text2
            )
        }
        AnimatedVisibility(visible = expanded, enter = expandVertically(), exit = shrinkVertically()) {
            HistoryDetails(e)
        }
    }
}

@Composable
private fun HistoryDetails(e: HistoryEntry) {
    val date = remember(e.time) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(e.time))
    }
    val quality = when (e.preset) {
        "HIGH" -> stringResource(R.string.preset_high)
        "MEDIUM" -> stringResource(R.string.preset_medium)
        "LOW" -> stringResource(R.string.preset_low)
        else -> "${e.targetSizeMb.roundToInt()} MB"
    }
    val inRes = if (e.inWidth > 0 && e.inHeight > 0) "${e.inWidth}×${e.inHeight}" else "-"
    val outRes = when {
        e.outWidth > 0 && e.outputHeight > 0 -> "${e.outWidth}×${e.outputHeight}"
        e.outputHeight > 0 -> "${e.outputHeight}p"
        else -> "-"
    }
    val bitrate = if (e.outBitrate > 0) {
        val kbps = e.outBitrate / 1000
        if (kbps >= 1000) String.format("%.1f Mbps", kbps / 1000f) else "$kbps kbps"
    } else "-"
    val audio = when {
        e.audioKbps < 0 -> stringResource(R.string.history_audio_removed)
        e.audioKbps > 0 -> "${e.audioKbps} kbps"
        else -> "-"
    }
    Column(Modifier.fillMaxWidth().padding(top = 10.dp, start = 4.dp, end = 4.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(VidPalette.line))
        Spacer(Modifier.height(8.dp))
        DetailRow(stringResource(R.string.history_saved_to), e.savedPath ?: stringResource(R.string.history_not_saved))
        DetailRow(stringResource(R.string.history_date), date)
        DetailRow(stringResource(R.string.history_compress_time), durationText(e.compressMs))
        DetailRow(stringResource(R.string.history_codec), codecLabel(e.videoMime))
        DetailRow(stringResource(R.string.history_quality), quality)
        DetailRow(stringResource(R.string.history_resolution), "$inRes → $outRes")
        DetailRow(stringResource(R.string.history_fps), "${fpsText(e.inFps)} → ${fpsText(e.outFps)}")
        DetailRow(stringResource(R.string.history_bitrate), bitrate)
        DetailRow(stringResource(R.string.history_audio), audio)
        DetailRow(stringResource(R.string.history_video_length), durationText(e.videoDurationMs))
    }
}
