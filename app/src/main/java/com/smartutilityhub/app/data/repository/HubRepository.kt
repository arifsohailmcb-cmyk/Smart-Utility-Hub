package com.smartutilityhub.app.data.repository

import com.smartutilityhub.app.data.local.NoteDao
import com.smartutilityhub.app.data.local.NoteEntity
import com.smartutilityhub.app.data.local.TodoDao
import com.smartutilityhub.app.data.local.TodoEntity
import com.smartutilityhub.app.data.local.TodoPriority
import com.smartutilityhub.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class HubRepository(
    private val noteDao: NoteDao,
    private val todoDao: TodoDao,
    val preferencesRepository: UserPreferencesRepository
) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.observeAllNotes()
    val recentNotes: Flow<List<NoteEntity>> = noteDao.observeRecentNotes(3)
    val noteCount: Flow<Int> = noteDao.observeNoteCount()

    val allTodos: Flow<List<TodoEntity>> = todoDao.observeAllTodos()
    val pendingTodos: Flow<List<TodoEntity>> = todoDao.observePendingTodos(4)
    val totalTodoCount: Flow<Int> = todoDao.observeTotalCount()
    val completedTodoCount: Flow<Int> = todoDao.observeCompletedCount()

    suspend fun addNote(title: String, content: String, colorIndex: Int, isPinned: Boolean = false) {
        val now = System.currentTimeMillis()
        noteDao.insert(
            NoteEntity(
                title = title.trim(),
                content = content.trim(),
                colorIndex = colorIndex,
                isPinned = isPinned,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateNote(note: NoteEntity) {
        noteDao.update(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleNotePin(note: NoteEntity) {
        noteDao.update(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.delete(note)
    }

    suspend fun clearAllNotes() {
        noteDao.deleteAll()
    }

    suspend fun addTodo(title: String, note: String = "", priority: Int = TodoPriority.MEDIUM) {
        todoDao.insert(
            TodoEntity(
                title = title.trim(),
                note = note.trim(),
                priority = priority
            )
        )
    }

    suspend fun updateTodo(todo: TodoEntity) {
        todoDao.update(todo)
    }

    suspend fun toggleTodoDone(todo: TodoEntity) {
        todoDao.update(todo.copy(isDone = !todo.isDone))
    }

    suspend fun deleteTodo(todo: TodoEntity) {
        todoDao.delete(todo)
    }

    suspend fun clearCompletedTodos() {
        todoDao.deleteCompleted()
    }

    suspend fun clearAllTodos() {
        todoDao.deleteAll()
    }

    suspend fun seedInitialDataIfNeeded() {
        val prefs = preferencesRepository.preferencesFlow.first()
        if (prefs.hasSeededSampleData) return

        val now = System.currentTimeMillis()
        noteDao.insert(
            NoteEntity(
                title = "Welcome to Smart Utility Hub",
                content = "Tap + to create a new note, pick a color accent, or pin important notes to keep them at the top. Everything is stored locally on your device with Room & DataStore.",
                colorIndex = 0,
                isPinned = true,
                createdAt = now,
                updatedAt = now
            )
        )
        noteDao.insert(
            NoteEntity(
                title = "Quick Tips",
                content = "• Use parentheses & percentages in the Calculator.\n• Switch between Clock, Stopwatch, and Timer.\n• Toggle Light/Dark mode anytime in Settings.",
                colorIndex = 2,
                isPinned = false,
                createdAt = now - 60_000,
                updatedAt = now - 60_000
            )
        )

        todoDao.insert(
            TodoEntity(
                title = "Explore Dark & Light themes in Settings",
                note = "Customize appearance and 24-hour clock format",
                priority = TodoPriority.MEDIUM,
                createdAt = now
            )
        )
        todoDao.insert(
            TodoEntity(
                title = "Try the calculator history sheet",
                note = "Tap the history icon to reuse past results",
                priority = TodoPriority.LOW,
                createdAt = now - 30_000
            )
        )
        todoDao.insert(
            TodoEntity(
                title = "Add your first personal task",
                note = "Organize tasks by Low, Medium, or High priority",
                priority = TodoPriority.HIGH,
                createdAt = now - 10_000
            )
        )

        preferencesRepository.markSampleDataSeeded()
    }
}
