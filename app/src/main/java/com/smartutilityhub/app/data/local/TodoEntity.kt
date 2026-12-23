package com.smartutilityhub.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object TodoPriority {
    const val LOW = 0
    const val MEDIUM = 1
    const val HIGH = 2
}

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val note: String = "",
    val isDone: Boolean = false,
    val priority: Int = TodoPriority.MEDIUM,
    val createdAt: Long = System.currentTimeMillis()
)
