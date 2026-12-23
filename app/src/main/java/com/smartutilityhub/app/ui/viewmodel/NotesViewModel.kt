package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartutilityhub.app.data.local.NoteEntity
import com.smartutilityhub.app.data.repository.HubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<NoteEntity> = emptyList(),
    val searchQuery: String = "",
    val totalCount: Int = 0
)

class NotesViewModel(private val repository: HubRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<NotesUiState> = combine(
        repository.allNotes,
        _searchQuery
    ) { notes, query ->
        val filtered = if (query.isBlank()) {
            notes
        } else {
            val q = query.trim().lowercase()
            notes.filter {
                it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
            }
        }
        NotesUiState(
            notes = filtered,
            searchQuery = query,
            totalCount = notes.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addNote(title: String, content: String, colorIndex: Int, isPinned: Boolean) = viewModelScope.launch {
        if (title.isBlank() && content.isBlank()) return@launch
        repository.addNote(
            title = if (title.isBlank()) "Untitled Note" else title,
            content = content,
            colorIndex = colorIndex,
            isPinned = isPinned
        )
    }

    fun updateNote(existing: NoteEntity, title: String, content: String, colorIndex: Int, isPinned: Boolean) =
        viewModelScope.launch {
            repository.updateNote(
                existing.copy(
                    title = if (title.isBlank()) "Untitled Note" else title.trim(),
                    content = content.trim(),
                    colorIndex = colorIndex,
                    isPinned = isPinned
                )
            )
        }

    fun togglePin(note: NoteEntity) = viewModelScope.launch {
        repository.toggleNotePin(note)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }

    class Factory(private val repository: HubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(repository) as T
        }
    }
}
