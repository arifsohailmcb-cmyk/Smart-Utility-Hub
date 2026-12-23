package com.smartutilityhub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartutilityhub.app.data.local.TodoEntity
import com.smartutilityhub.app.data.repository.HubRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TodoFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    DONE("Done")
}

data class TodosUiState(
    val items: List<TodoEntity> = emptyList(),
    val filter: TodoFilter = TodoFilter.ALL,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val completedCount: Int = 0
) {
    val progress: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}

class TodosViewModel(private val repository: HubRepository) : ViewModel() {

    private val _filter = MutableStateFlow(TodoFilter.ALL)

    val uiState: StateFlow<TodosUiState> = combine(
        repository.allTodos,
        _filter
    ) { all, filter ->
        val filtered = when (filter) {
            TodoFilter.ALL -> all
            TodoFilter.ACTIVE -> all.filter { !it.isDone }
            TodoFilter.DONE -> all.filter { it.isDone }
        }
        val completed = all.count { it.isDone }
        TodosUiState(
            items = filtered,
            filter = filter,
            totalCount = all.size,
            activeCount = all.size - completed,
            completedCount = completed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodosUiState()
    )

    fun setFilter(filter: TodoFilter) {
        _filter.value = filter
    }

    fun addTodo(title: String, note: String, priority: Int) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        repository.addTodo(title = title, note = note, priority = priority)
    }

    fun updateTodo(existing: TodoEntity, title: String, note: String, priority: Int) =
        viewModelScope.launch {
            if (title.isBlank()) return@launch
            repository.updateTodo(
                existing.copy(
                    title = title.trim(),
                    note = note.trim(),
                    priority = priority
                )
            )
        }

    fun toggleDone(todo: TodoEntity) = viewModelScope.launch {
        repository.toggleTodoDone(todo)
    }

    fun deleteTodo(todo: TodoEntity) = viewModelScope.launch {
        repository.deleteTodo(todo)
    }

    fun clearCompleted() = viewModelScope.launch {
        repository.clearCompletedTodos()
    }

    class Factory(private val repository: HubRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodosViewModel(repository) as T
        }
    }
}
