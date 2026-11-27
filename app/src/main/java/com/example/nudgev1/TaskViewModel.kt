package com.example.nudgev1

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.Subtask
import com.example.nudgev1.data.Task
import com.example.nudgev1.data.TaskWithSubtasks
import com.example.nudgev1.data.UserStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.temporal.ChronoUnit
import java.util.Locale

private val legacyDateTime: DateTimeFormatter = DateTimeFormatterBuilder()
    .parseCaseInsensitive().appendPattern("M/d/yyyy h:mm a").toFormatter(Locale.US)
private val legacyDateTime24: DateTimeFormatter = DateTimeFormatterBuilder()
    .appendPattern("M/d/yyyy H:mm").toFormatter(Locale.US)
private val legacyDate: DateTimeFormatter = DateTimeFormatterBuilder()
    .parseCaseInsensitive().appendPattern("M/d/yyyy").toFormatter(Locale.US)
private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val weekdayTimeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE h:mm a", Locale.US)
private val monthDayFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)

fun parseLegacyDeadline(text: String, zone: ZoneId): Long? {
    val s = text.trim().replace(Regex("\\s+"), " ")
    if (s.isEmpty()) return null
    runCatching {
        return java.time.LocalDateTime.parse(s, legacyDateTime).atZone(zone).toInstant().toEpochMilli()
    }
    runCatching {
        return java.time.LocalDateTime.parse(s, legacyDateTime24).atZone(zone).toInstant().toEpochMilli()
    }
    runCatching {
        return LocalDate.parse(s, legacyDate).atTime(23, 59).atZone(zone).toInstant().toEpochMilli()
    }
    return null
}

enum class TaskGroup { OVERDUE, TODAY, UPCOMING, NO_DATE, DONE }

fun groupOf(task: Task, now: ZonedDateTime): TaskGroup {
    if (task.isCompleted) return TaskGroup.DONE
    val due = task.dueAt ?: return TaskGroup.NO_DATE
    val dueTime = Instant.ofEpochMilli(due).atZone(now.zone)
    return when {
        dueTime.isBefore(now) -> TaskGroup.OVERDUE
        dueTime.toLocalDate() == now.toLocalDate() -> TaskGroup.TODAY
        else -> TaskGroup.UPCOMING
    }
}

fun isDueToday(task: Task, now: ZonedDateTime): Boolean {
    val due = task.dueAt ?: return false
    return Instant.ofEpochMilli(due).atZone(now.zone).toLocalDate() == now.toLocalDate()
}

fun applyCompletion(stats: UserStats, today: Long): UserStats {
    val last = stats.lastActiveDay
    val streak = when (last) {
        today -> maxOf(stats.currentStreak, 1)
        today - 1 -> stats.currentStreak + 1
        else -> 1
    }
    return stats.copy(
        currentStreak = streak,
        longestStreak = maxOf(stats.longestStreak, streak),
        totalTasksCompleted = stats.totalTasksCompleted + 1,
        lastActiveDay = today
    )
}

fun visibleStreak(stats: UserStats, today: Long): Int {
    val last = stats.lastActiveDay ?: return 0
    return if (last >= today - 1) stats.currentStreak else 0
}

fun formatTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(millis).atZone(zone).format(timeFmt)

fun formatMinutesOfDay(minutes: Int): String =
    LocalTime.of((minutes / 60) % 24, minutes % 60).format(timeFmt)

fun relativeDue(dueAt: Long, now: ZonedDateTime): String {
    val due = Instant.ofEpochMilli(dueAt).atZone(now.zone)
    val today = now.toLocalDate()
    if (due.isBefore(now)) {
        val days = ChronoUnit.DAYS.between(due.toLocalDate(), today)
        return if (days <= 0) "Overdue" else "Overdue ${days}d"
    }
    val minutes = Duration.between(now, due).toMinutes()
    val dueDate = due.toLocalDate()
    return when {
        minutes < 60 -> "in ${maxOf(minutes, 1)} min"
        dueDate == today -> "${minutes / 60}h left"
        dueDate == today.plusDays(1) -> "Tomorrow ${due.format(timeFmt)}"
        ChronoUnit.DAYS.between(today, dueDate) < 7 -> due.format(weekdayTimeFmt)
        else -> due.format(monthDayFmt)
    }
}

fun monthCells(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val lead = first.dayOfWeek.value % 7
    val cells = MutableList<LocalDate?>(lead) { null }
    for (d in 1..month.lengthOfMonth()) cells.add(month.atDay(d))
    while (cells.size % 7 != 0) cells.add(null)
    return cells
}

enum class Badge(val title: String, val hint: String) {
    FIRST_STEP("First step", "Finish your first task"),
    STREAK_7("7-day streak", "Get things done 7 days in a row"),
    FOCUS_10H("10 focus hours", "Focus for 10 hours in total"),
    EARLY_BIRD("Early bird", "Finish a task a full day early"),
    FIFTY("50 tasks", "Finish 50 tasks")
}

fun earnedBadges(stats: UserStats, tasks: List<Task>): Set<Badge> {
    val earned = mutableSetOf<Badge>()
    if (stats.totalTasksCompleted >= 1) earned += Badge.FIRST_STEP
    if (stats.longestStreak >= 7) earned += Badge.STREAK_7
    if (stats.totalFocusMinutes >= 600) earned += Badge.FOCUS_10H
    if (stats.totalTasksCompleted >= 50) earned += Badge.FIFTY
    val dayMs = 24 * 60 * 60_000L
    if (tasks.any { t -> t.isCompleted && t.completedAt != null && t.dueAt != null && t.dueAt - t.completedAt >= dayMs }) {
        earned += Badge.EARLY_BIRD
    }
    return earned
}

enum class Repeat(val label: String) {
    NONE("Doesn't repeat"),
    DAILY("Every day"),
    WEEKLY("Every week"),
    MONTHLY("Every month");

    companion object {
        fun from(value: String?): Repeat = values().firstOrNull { it.name == value } ?: NONE
    }
}

fun nextOccurrence(dueAt: Long, repeat: Repeat, now: Long, zone: ZoneId): Long? {
    if (repeat == Repeat.NONE) return null
    var next = Instant.ofEpochMilli(dueAt).atZone(zone)
    do {
        next = when (repeat) {
            Repeat.DAILY -> next.plusDays(1)
            Repeat.WEEKLY -> next.plusWeeks(1)
            Repeat.MONTHLY -> next.plusMonths(1)
            Repeat.NONE -> return null
        }
    } while (next.toInstant().toEpochMilli() <= now)
    return next.toInstant().toEpochMilli()
}

fun matchesQuery(task: Task, query: String): Boolean {
    val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return true
    val haystack = listOf(task.title, task.subject, task.category).joinToString(" ").lowercase()
    return words.all { it in haystack }
}

fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..17 -> "Good afternoon"
    in 18..21 -> "Good evening"
    else -> "Still up"
}

fun widgetTasks(tasks: List<Task>, now: ZonedDateTime, limit: Int): List<Task> =
    tasks.filter { !it.isCompleted }
        .sortedWith(compareBy(nullsLast()) { it.dueAt })
        .take(limit)

suspend fun recordFocus(db: AppDatabase, taskId: Int?, minutes: Long) {
    val dao = db.taskDao()
    if (taskId != null && taskId > 0) {
        dao.getTask(taskId)?.let { dao.updateTask(it.copy(studyDuration = it.studyDuration + minutes)) }
    }
    val stats = dao.getUserStatsOnce() ?: UserStats()
    dao.insertOrUpdateStats(stats.copy(totalFocusMinutes = stats.totalFocusMinutes + minutes))
}

/** Completes a task the same way everywhere (app, alarm screen): stats, streak and the next repeat. */
suspend fun markTaskDone(context: Context, task: Task, now: Long = System.currentTimeMillis()) {
    if (task.isCompleted) return
    val dao = AppDatabase.getDatabase(context).taskDao()
    val firstTime = task.completedAt == null
    dao.updateTask(task.copy(isCompleted = true, completedAt = task.completedAt ?: now))
    NotificationHelper.cancel(context, task.id)
    if (!firstTime) return
    val stats = dao.getUserStatsOnce() ?: UserStats()
    dao.insertOrUpdateStats(applyCompletion(stats, LocalDate.now().toEpochDay()))
    val due = task.dueAt ?: return
    val next = nextOccurrence(due, Repeat.from(task.repeat), now, ZoneId.systemDefault()) ?: return
    val copy = task.copy(id = 0, dueAt = next, isCompleted = false, completedAt = null, studyDuration = 0L)
    val id = dao.insertTask(copy).toInt()
    dao.replaceSubtasks(id, dao.getSubtasks(task.id).map { it.copy(done = false) })
    NotificationHelper.schedule(context, copy.copy(id = id))
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.taskDao()
    private val app get() = getApplication<Application>()

    val tasks: StateFlow<List<TaskWithSubtasks>> = dao.getTasksWithSubtasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStats: StateFlow<UserStats> = dao.getUserStats()
        .map { it ?: UserStats() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStats())

    fun saveTask(task: Task, subtasks: List<Subtask>) {
        viewModelScope.launch {
            val id = if (task.id == 0) {
                dao.insertTask(task).toInt()
            } else {
                dao.updateTask(task)
                task.id
            }
            dao.replaceSubtasks(id, subtasks)
            dao.getTask(id)?.let { NotificationHelper.schedule(app, it) }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (!task.isCompleted) {
                markTaskDone(app, task, now)
            } else {
                val updated = task.copy(isCompleted = false)
                dao.updateTask(updated)
                NotificationHelper.schedule(app, updated)
            }
        }
    }

    fun setSubtaskDone(subtask: Subtask, done: Boolean) {
        viewModelScope.launch { dao.setSubtaskDone(subtask.id, done) }
    }

    fun deleteTask(item: TaskWithSubtasks) {
        viewModelScope.launch {
            NotificationHelper.cancel(app, item.task.id)
            dao.deleteTask(item.task)
        }
    }

    fun restoreTask(item: TaskWithSubtasks) {
        viewModelScope.launch {
            val id = dao.insertTask(item.task).toInt()
            dao.replaceSubtasks(id, item.subtasks)
            NotificationHelper.schedule(app, item.task.copy(id = id))
        }
    }

    fun rescheduleReminders() {
        viewModelScope.launch { NotificationHelper.rescheduleAll(app) }
    }

    fun resetAll() {
        viewModelScope.launch {
            dao.getTasksWithReminders().forEach { NotificationHelper.cancel(app, it.id) }
            dao.deleteAllTasks()
            dao.deleteStats()
            db.classDao().deleteAllClasses()
            db.chatDao().clear()
        }
    }
}

/**
 * Where the app tour's tip bubble goes: below a target in the top half of the screen,
 * above one in the bottom half, centered when there is no target, and always kept on screen.
 */
fun tooltipTop(
    targetTop: Float?,
    targetBottom: Float?,
    screenHeight: Float,
    cardHeight: Float,
    gap: Float,
    minTop: Float,
    maxBottom: Float
): Float {
    val y = if (targetTop == null || targetBottom == null) {
        (screenHeight - cardHeight) / 2f
    } else if ((targetTop + targetBottom) / 2f > screenHeight / 2f) {
        targetTop - gap - cardHeight
    } else {
        targetBottom + gap
    }
    return y.coerceIn(minTop, maxOf(minTop, maxBottom - cardHeight))
}
