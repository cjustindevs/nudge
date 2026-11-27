package com.example.nudgev1.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    // --- TASKS ---
    @Transaction
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getTasksWithSubtasks(): Flow<List<TaskWithSubtasks>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTask(id: Int): Task?

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND dueAt IS NOT NULL AND (reminderMinutes IS NOT NULL OR alarm = 1)")
    suspend fun getTasksWithReminders(): List<Task>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    // --- SUBTASKS ---
    @Query("SELECT * FROM subtasks WHERE taskId = :taskId ORDER BY position")
    suspend fun getSubtasks(taskId: Int): List<Subtask>

    @Query("DELETE FROM subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksFor(taskId: Int)

    @Insert
    suspend fun insertSubtasks(subtasks: List<Subtask>)

    @Query("UPDATE subtasks SET done = :done WHERE id = :id")
    suspend fun setSubtaskDone(id: Int, done: Boolean)

    @Transaction
    suspend fun replaceSubtasks(taskId: Int, subtasks: List<Subtask>) {
        deleteSubtasksFor(taskId)
        if (subtasks.isNotEmpty()) {
            insertSubtasks(subtasks.mapIndexed { i, s -> s.copy(id = 0, taskId = taskId, position = i) })
        }
    }

    // --- USER STATS ---
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStatsOnce(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: UserStats)

    @Query("DELETE FROM user_stats")
    suspend fun deleteStats()
}
