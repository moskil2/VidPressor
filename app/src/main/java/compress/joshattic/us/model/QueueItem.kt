package compress.joshattic.us.model

import android.net.Uri

enum class QueueStatus {
    /** Picked but not configured yet. */
    DRAFT,
    QUEUED,
    COMPRESSING,
    DONE,
    FAILED,
    CANCELLED
}

data class QueueItem(
    val id: Long,
    val uri: Uri,
    val name: String?,
    val status: QueueStatus = QueueStatus.DRAFT,
    /** Per-file settings: draft edits while DRAFT, the frozen settings once QUEUED. */
    val config: CompressorUiState? = null,
    val progress: Float = 0f,
    val outputPath: String? = null,
    val outputSize: Long = 0L,
    val error: String? = null,
    val warnings: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val saveError: String? = null,
    /** Checkbox on the list: the target of the batch presets and "Start all". */
    val checked: Boolean = false,
    /** Quick settings shown under the file on the list. */
    val expanded: Boolean = false
) {
    val originalSize: Long get() = config?.originalSize ?: 0L

    /** Estimated output size in MB for a draft, matching the settings screen estimate. */
    val estimatedMb: Float get() = config?.let { maxOf(it.targetSizeMb, it.minimumSizeMb) } ?: 0f

    /** True when the current settings would produce a file bigger than the original. */
    val estimateLargerThanOriginal: Boolean get() {
        val originalMb = originalSize / (1024f * 1024f)
        return originalMb > 0 && estimatedMb > (originalMb + 0.01f)
    }
    val isActive: Boolean get() = status == QueueStatus.QUEUED || status == QueueStatus.COMPRESSING
    val isLargerThanOriginal: Boolean get() = status == QueueStatus.DONE && originalSize > 0 && outputSize > originalSize
}
