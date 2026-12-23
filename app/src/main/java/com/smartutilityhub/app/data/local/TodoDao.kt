package com.smartutilityhub.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY isDone ASC, priority DESC, createdAt DESC")
    fun observeAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos WHERE isDone = 0 ORDER BY priority DESC, createdAt DESC LIMIT :limit")
    fun observePendingTodos(limit: Int): Flow<List<TodoEntity>>

    @Query("SELECT COUNT(*) FROM todos")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM todos WHERE isDone = 1")
    fun observeCompletedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: TodoEntity): Long

    @Update
    suspend fun update(todo: TodoEntity)

    @Delete
    suspend fun delete(todo: TodoEntity)

    @Query("DELETE FROM todos WHERE isDone = 1")
    suspend fun deleteCompleted()

    @Query("DELETE FROM todos")
    suspend fun deleteAll()
}
