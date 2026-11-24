package com.example.nudgev1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.ClassSchedule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDateTime

fun dayBit(day: DayOfWeek): Int = 1 shl (day.value - 1)

fun ClassSchedule.meetsOn(day: DayOfWeek): Boolean = days and dayBit(day) != 0

fun parseLegacyTime(text: String): Int? {
    val m = Regex("^(\\d{1,2}):(\\d{2})\\s*([AaPp][Mm])$").find(text.trim()) ?: return null
    val hour = m.groupValues[1].toInt()
    val minute = m.groupValues[2].toInt()
    if (hour !in 1..12 || minute !in 0..59) return null
    val pm = m.groupValues[3].uppercase() == "PM"
    val h24 = (hour % 12) + if (pm) 12 else 0
    return h24 * 60 + minute
}

fun nextClass(classes: List<ClassSchedule>, now: LocalDateTime): Pair<ClassSchedule, LocalDateTime>? {
    var best: Pair<ClassSchedule, LocalDateTime>? = null
    for (offset in 0..7) {
        val date = now.toLocalDate().plusDays(offset.toLong())
        for (c in classes) {
            if (!c.meetsOn(date.dayOfWeek)) continue
            val start = date.atStartOfDay().plusMinutes(c.startMinutes.toLong())
            val end = date.atStartOfDay().plusMinutes(c.endMinutes.toLong())
            val relevant = !start.isBefore(now) || (now.isBefore(end) && !now.isBefore(start))
            if (relevant && (best == null || start.isBefore(best.second))) best = c to start
        }
        if (best != null) return best
    }
    return best
}

class ClassViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.classDao()

    val classes: StateFlow<List<ClassSchedule>> = dao.getAllClasses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addClass(classSchedule: ClassSchedule) {
        viewModelScope.launch {
            dao.insertClass(classSchedule)
        }
    }

    fun updateClass(classSchedule: ClassSchedule) {
        viewModelScope.launch {
            dao.updateClass(classSchedule)
        }
    }

    fun deleteClass(classSchedule: ClassSchedule) {
        viewModelScope.launch {
            dao.deleteClass(classSchedule)
        }
    }
}
