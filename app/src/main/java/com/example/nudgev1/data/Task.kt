package com.example.nudgev1.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val category: String, // "Assignment", "Exam", "Project", "Personal"
    val priority: String = "Medium", // "High", "Medium", "Low"
    val dueAt: Long? = null,
    val reminderMinutes: Int? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val studyDuration: Long = 0L,
    val repeat: String? = null,
    @ColumnInfo(defaultValue = "0") val alarm: Boolean = false
)

@Entity(
    tableName = "subtasks",
    foreignKeys = [ForeignKey(
        entity = Task::class,
        parentColumns = ["id"],
        childColumns = ["taskId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("taskId")]
)
data class Subtask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskId: Int,
    val title: String,
    val done: Boolean = false,
    val position: Int = 0
)

data class TaskWithSubtasks(
    @Embedded val task: Task,
    @Relation(parentColumn = "id", entityColumn = "taskId")
    val subtasks: List<Subtask>
)
