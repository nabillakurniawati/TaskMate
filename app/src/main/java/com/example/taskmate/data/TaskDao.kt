package com.example.taskmate.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE userEmail = :email ORDER BY isDone ASC, id DESC")
    fun getByUser(email: String): List<Task>

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, id DESC")
    fun getAll(): List<Task>

    @Insert
    fun insert(task: Task)

    @Update
    fun update(task: Task)

    @Delete
    fun delete(task: Task)

    @Query("DELETE FROM tasks")
    fun deleteAll()

    @Query("DELETE FROM tasks WHERE userEmail = :email")
    fun deleteByUser(email: String)
}
