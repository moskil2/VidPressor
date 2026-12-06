package compress.joshattic.us.queue

import compress.joshattic.us.model.QueueItem
import compress.joshattic.us.model.QueueStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Process-wide compression queue. Lives outside the ViewModel so a running queue
 * survives the activity being finished while the foreground service keeps the process alive.
 */
object CompressionQueue {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _items = MutableStateFlow<List<QueueItem>>(emptyList())
    val items = _items.asStateFlow()

    private var nextId = 1L
    private var runnerJob: Job? = null
    private var currentItemJob: Job? = null

    fun newId(): Long = nextId++

    fun get(id: Long): QueueItem? = _items.value.firstOrNull { it.id == id }

    fun add(newItems: List<QueueItem>) {
        _items.update { it + newItems }
    }

    fun update(id: Long, transform: (QueueItem) -> QueueItem) {
        _items.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    fun remove(id: Long) {
        _items.update { list -> list.filterNot { it.id == id } }
    }

    fun removeWhere(predicate: (QueueItem) -> Boolean) {
        _items.update { list -> list.filterNot(predicate) }
    }

    val hasActiveWork: Boolean get() = _items.value.any { it.isActive }

    /** Starts the sequential runner if it isn't running already. */
    fun ensureRunning(worker: suspend (QueueItem) -> Unit) {
        if (runnerJob?.isActive == true) return
        runnerJob = scope.launch {
            while (true) {
                val next = _items.value.firstOrNull { it.status == QueueStatus.QUEUED } ?: break
                update(next.id) { it.copy(status = QueueStatus.COMPRESSING, progress = 0f) }
                val job = launch {
                    try {
                        worker(next.copy(status = QueueStatus.COMPRESSING))
                    } catch (e: CancellationException) {
                        // Cancelled by the user; status was already set by cancel().
                    } catch (e: Exception) {
                        e.printStackTrace()
                        update(next.id) { it.copy(status = QueueStatus.FAILED, error = e.localizedMessage ?: e.toString()) }
                    }
                }
                currentItemJob = job
                job.join()
                currentItemJob = null
                // A worker that returned without a final state must not block the queue.
                update(next.id) {
                    if (it.status == QueueStatus.COMPRESSING) it.copy(status = QueueStatus.FAILED) else it
                }
            }
        }
    }

    fun cancel(id: Long) {
        val item = get(id) ?: return
        if (item.status == QueueStatus.COMPRESSING) {
            update(id) { it.copy(status = QueueStatus.CANCELLED, progress = 0f) }
            currentItemJob?.cancel()
        } else if (item.status == QueueStatus.QUEUED) {
            update(id) { it.copy(status = QueueStatus.CANCELLED, progress = 0f) }
        }
    }

    fun cancelAll() {
        _items.value.filter { it.isActive }.forEach { cancel(it.id) }
    }
}
