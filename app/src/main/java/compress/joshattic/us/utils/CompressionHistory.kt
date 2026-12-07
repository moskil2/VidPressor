package compress.joshattic.us.utils

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * One finished compression, as shown in the history screen. Values are recorded once, when the
 * compression ends (and the save location when the file is saved): history, not the file's current state.
 * Fields added in 0.1.3 are 0 / null in entries recorded by 0.1.2.
 */
data class HistoryEntry(
    val time: Long,
    val name: String,
    val originalSize: Long,
    val outputSize: Long,
    /** Output video codec, e.g. "video/hevc". */
    val videoMime: String,
    /** QualityPreset name: HIGH, MEDIUM, LOW or CUSTOM (target size). */
    val preset: String,
    val targetSizeMb: Float,
    /** Output height in pixels, 0 when unknown. */
    val outputHeight: Int,
    /** Queue item id, to attach the save location later (ids restart each app launch: newest match wins). */
    val queueId: Long = 0L,
    /** Wall time of the whole compression in ms, 0 when unknown. */
    val compressMs: Long = 0L,
    val inWidth: Int = 0,
    val inHeight: Int = 0,
    val inFps: Float = 0f,
    val outWidth: Int = 0,
    val outFps: Float = 0f,
    /** Overall output bitrate in bits/s, 0 when unknown. */
    val outBitrate: Int = 0,
    /** Audio bitrate in kbps; -1 = audio removed; 0 = unknown. */
    val audioKbps: Int = 0,
    val videoDurationMs: Long = 0L,
    /** Small JPEG in the app's private files. */
    val thumbPath: String? = null,
    /** Where the output file was saved, e.g. "Movies/VidPressor/clip.mp4"; null = not saved. */
    val savedPath: String? = null
)

/**
 * Last 100 finished compressions, newest first. Kept only on the phone (app preferences and
 * private files), never sent anywhere.
 */
object CompressionHistory {
    private const val PREFS = "compression_history"
    private const val KEY = "entries"
    private const val THUMB_DIR = "history_thumbs"
    private const val THUMB_PX = 200
    const val MAX_ENTRIES = 100

    private val _entries = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val entries: StateFlow<List<HistoryEntry>> = _entries.asStateFlow()
    @Volatile private var loaded = false

    @Synchronized
    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val raw = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        _entries.value = try {
            if (raw == null) emptyList() else {
                val arr = JSONArray(raw)
                List(arr.length()) { i -> fromJson(arr.getJSONObject(i)) }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Adds an entry (newest first), keeps at most 100 and removes the thumbnails of dropped ones. */
    @Synchronized
    fun add(context: Context, entry: HistoryEntry) {
        load(context)
        val all = listOf(entry) + _entries.value
        all.drop(MAX_ENTRIES).forEach { deleteThumb(it) }
        val list = all.take(MAX_ENTRIES)
        _entries.value = list
        save(context, list)
    }

    /** Records where the output of queue item [queueId] was saved (newest entry with that id). */
    @Synchronized
    fun setSavedPath(context: Context, queueId: Long, path: String) {
        load(context)
        val list = _entries.value
        val index = list.indexOfFirst { it.queueId == queueId && it.queueId != 0L }
        if (index < 0) return
        val updated = list.toMutableList().also { it[index] = it[index].copy(savedPath = path) }
        _entries.value = updated
        save(context, updated)
    }

    @Synchronized
    fun clear(context: Context) {
        loaded = true
        _entries.value.forEach { deleteThumb(it) }
        _entries.value = emptyList()
        save(context, emptyList())
    }

    /** Saves a small frame of the source video (1 s in) for the history list. Call off the main thread. */
    fun saveThumbnail(context: Context, source: Uri, time: Long): String? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, source)
            val frame = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime ?: return null
            val scale = THUMB_PX.toFloat() / maxOf(frame.width, frame.height)
            val small = if (scale < 1f) Bitmap.createScaledBitmap(
                frame,
                (frame.width * scale).toInt().coerceAtLeast(1),
                (frame.height * scale).toInt().coerceAtLeast(1),
                true
            ) else frame
            val dir = File(context.applicationContext.filesDir, THUMB_DIR).apply { mkdirs() }
            val file = File(dir, "h_$time.jpg")
            FileOutputStream(file).use { small.compress(Bitmap.CompressFormat.JPEG, 80, it) }
            file.absolutePath
        } catch (e: Exception) {
            null
        } finally {
            try { retriever.release() } catch (_: Exception) {}
        }
    }

    private fun deleteThumb(e: HistoryEntry) {
        e.thumbPath?.let { try { File(it).delete() } catch (_: Exception) {} }
    }

    private fun fromJson(o: JSONObject) = HistoryEntry(
        time = o.optLong("time"),
        name = o.optString("name"),
        originalSize = o.optLong("orig"),
        outputSize = o.optLong("out"),
        videoMime = o.optString("mime"),
        preset = o.optString("preset"),
        targetSizeMb = o.optDouble("target", 0.0).toFloat(),
        outputHeight = o.optInt("height"),
        queueId = o.optLong("qid"),
        compressMs = o.optLong("ms"),
        inWidth = o.optInt("inW"),
        inHeight = o.optInt("inH"),
        inFps = o.optDouble("inFps", 0.0).toFloat(),
        outWidth = o.optInt("outW"),
        outFps = o.optDouble("outFps", 0.0).toFloat(),
        outBitrate = o.optInt("outBr"),
        audioKbps = o.optInt("audio"),
        videoDurationMs = o.optLong("dur"),
        thumbPath = if (o.has("thumb")) o.optString("thumb") else null,
        savedPath = if (o.has("saved")) o.optString("saved") else null
    )

    private fun save(context: Context, list: List<HistoryEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject()
                    .put("time", e.time)
                    .put("name", e.name)
                    .put("orig", e.originalSize)
                    .put("out", e.outputSize)
                    .put("mime", e.videoMime)
                    .put("preset", e.preset)
                    .put("target", e.targetSizeMb.toDouble())
                    .put("height", e.outputHeight)
                    .put("qid", e.queueId)
                    .put("ms", e.compressMs)
                    .put("inW", e.inWidth)
                    .put("inH", e.inHeight)
                    .put("inFps", e.inFps.toDouble())
                    .put("outW", e.outWidth)
                    .put("outFps", e.outFps.toDouble())
                    .put("outBr", e.outBitrate)
                    .put("audio", e.audioKbps)
                    .put("dur", e.videoDurationMs)
                    .apply {
                        e.thumbPath?.let { put("thumb", it) }
                        e.savedPath?.let { put("saved", it) }
                    }
            )
        }
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }
}
