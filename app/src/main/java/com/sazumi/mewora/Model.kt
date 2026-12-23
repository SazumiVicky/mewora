package com.sazumi.mewora

import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SazumiPreview(val sazumi_items: List<SazumiMedia>, val sazumi_index: Int, val sazumi_owned: Boolean)

class SazumiModel(sazumi_app: Application) : AndroidViewModel(sazumi_app) {
    private val sazumi_store = SazumiStore(sazumi_app)

    var sazumi_source by mutableStateOf<SazumiSource?>(null)
        private set
    var sazumi_statuses by mutableStateOf(emptyList<SazumiMedia>())
        private set
    var sazumi_saved by mutableStateOf(emptyList<SazumiMedia>())
        private set
    var sazumi_installed by mutableStateOf(SazumiSource.entries.filter { sazumi_store.sazumi_installed(it) }.toSet())
        private set
    var sazumi_linked by mutableStateOf(SazumiSource.entries.filter { sazumi_store.sazumi_tree(it) != null }.toSet())
        private set
    var sazumi_ready by mutableStateOf(false)
        private set
    var sazumi_pulling by mutableStateOf(false)
        private set
    var sazumi_busy by mutableStateOf(false)
        private set
    var sazumi_preview by mutableStateOf<SazumiPreview?>(null)

    val sazumi_keys by derivedStateOf { sazumi_saved.mapTo(HashSet()) { it.sazumi_key } }

    fun sazumi_toast(sazumi_text: String) =
        Toast.makeText(getApplication<Application>(),sazumi_text, Toast.LENGTH_SHORT).show()

    fun sazumi_open(sazumi_next: SazumiSource) {
        sazumi_statuses = emptyList()
        sazumi_ready = false
        sazumi_source = sazumi_next
        sazumi_refresh()
    }

    fun sazumi_leave() {
        sazumi_source = null
    }

    fun sazumi_grant(sazumi_next: SazumiSource, sazumi_tree: Uri) {
        if (sazumi_store.sazumi_grant(sazumi_next, sazumi_tree)) {
            sazumi_open(sazumi_next)
        } else {
            sazumi_toast("That is not the ${sazumi_next.sazumi_title} status folder")
        }
    }

    fun sazumi_refresh(sazumi_pull: Boolean = false) {
        viewModelScope.launch {
            sazumi_pulling = sazumi_pull
            val sazumi_current = sazumi_source
            withContext(Dispatchers.IO) {
                val sazumi_found = SazumiSource.entries.filter(sazumi_store::sazumi_installed).toSet()
                val sazumi_allowed = SazumiSource.entries.filter { sazumi_store.sazumi_tree(it) != null }.toSet()
                val sazumi_kept = sazumi_store.sazumi_saved()
                val sazumi_fresh = sazumi_current?.let(sazumi_store::sazumi_statuses)
                withContext(Dispatchers.Main) {
                    sazumi_installed = sazumi_found
                    sazumi_linked = sazumi_allowed
                    sazumi_saved = sazumi_kept
                    if (sazumi_fresh != null && sazumi_current == sazumi_source) {
                        sazumi_statuses = sazumi_fresh
                        sazumi_ready = true
                    }
                }
            }
            if (sazumi_pull) {
                delay(400)
                sazumi_pulling = false
            }
        }
    }

    fun sazumi_save(sazumi_items: List<SazumiMedia>) {
        val sazumi_todo = sazumi_items.filter { it.sazumi_key !in sazumi_keys }
        if (sazumi_todo.isEmpty()) return sazumi_toast("Already in your gallery")
        if (sazumi_busy) return
        sazumi_busy = true
        viewModelScope.launch {
            val sazumi_done = withContext(Dispatchers.IO) { sazumi_todo.count(sazumi_store::sazumi_save) }
            sazumi_saved = withContext(Dispatchers.IO) { sazumi_store.sazumi_saved() }
            sazumi_busy = false
            val sazumi_failed = sazumi_todo.size - sazumi_done
            sazumi_toast(
                when {
                    sazumi_failed > 0 -> "$sazumi_done saved, $sazumi_failed failed"
                    sazumi_done == 1 -> "Saved to gallery"
                    else -> "$sazumi_done items saved to gallery"
                }
            )
        }
    }

    fun sazumi_delete(sazumi_items: List<SazumiMedia>) {
        viewModelScope.launch {
            val sazumi_done = withContext(Dispatchers.IO) { sazumi_items.count(sazumi_store::sazumi_delete) }
            sazumi_saved = withContext(Dispatchers.IO) { sazumi_store.sazumi_saved() }
            sazumi_toast(if (sazumi_done == sazumi_items.size) "Deleted" else "Some items could not be deleted")
        }
    }
}
