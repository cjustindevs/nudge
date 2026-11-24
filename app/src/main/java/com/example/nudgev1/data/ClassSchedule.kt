package com.example.nudgev1.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classes")
data class ClassSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val room: String,
    val startMinutes: Int = 8 * 60,
    val endMinutes: Int = 9 * 60 + 30,
    val days: Int = WEEKDAYS,
    val colorIndex: Int = 0
) {
    companion object {
        const val WEEKDAYS = 0b0011111
    }
}
