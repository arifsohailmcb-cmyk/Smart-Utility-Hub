package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartutilityhub.app.data.local.NoteEntity
import com.smartutilityhub.app.data.local.TodoEntity
import com.smartutilityhub.app.data.repository.HubRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val noteCount: Int = 0,
    val totalTodos: Int = 0,
    val completedTodos: Int = 0,
    val recentNotes: List<NoteEntity> = emptyList(),
    val pendingTodos: List<TodoEntity> = emptyList()
) {
    val pendingTodoCount: Int get() = (totalTodos - completedTodos).coerceAtLeast(0)
    val completionProgress: Float
        get() = if (totalTodos == 0) 0f else completedTodos.toFloat() / totalTodos.toFloat()
}

class HomeViewModel(private val repository: HubRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.noteCount,
        repository.totalTodoCount,
        repository.completedTodoCount,
        repository.recentNotes,
        repository.pendingTodos
    ) { noteCount, totalTodos, completedTodos, recentNotes, pendingTodos ->
        HomeUiState(
            noteCount = noteCount,
            totalTodos = totalTodos,
            completedTodos = completedTodos,
            recentNotes = recentNotes,
            pendingTodos = pendingTodos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun toggleTodo(todo: TodoEntity) = viewModelScope.launch {
        repository.toggleTodoDone(todo)
    }

    class Factory(private val repository: HubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
