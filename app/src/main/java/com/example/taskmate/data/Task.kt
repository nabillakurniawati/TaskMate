package com.example.taskmate.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val course: String,
    val description: String,
    val deadline: String,
    val priority: String = "Normal",
    val isDone: Boolean = false,
    val userEmail: String = "naila@taskmate.app"
)
