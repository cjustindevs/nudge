package com.example.nudgev1

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

fun reminderTrigger(dueAt: Long?, reminderMinutes: Int?, now: Long): Long? {
    if (dueAt == null || reminderMinutes == null || dueAt <= now) return null
    val trigger = dueAt - reminderMinutes * 60_000L
    return if (trigger <= now) dueAt else trigger
}

/** When the due alarm should ring: exactly at the due time, if it is on and still ahead. */
fun alarmTrigger(task: Task, now: Long): Long? {
    val due = task.dueAt ?: return null
    if (!task.alarm || task.isCompleted || due <= now) return null
    return due
}

/** The reminder time for a task, dropped when the alarm already rings at that same moment. */
fun taskReminderTrigger(task: Task, now: Long): Long? {
    val trigger = reminderTrigger(task.dueAt, task.reminderMinutes, now) ?: return null
    return if (trigger == alarmTrigger(task, now)) null else trigger
}

fun snoozeUntil(now: Long, minutes: Int): Long = now + minutes * 60_000L

/** Lets an open alarm screen close itself when its alarm is stopped from somewhere else. */
object AlarmEvents {
    private val _stopped = MutableSharedFlow<Int>(extraBufferCapacity = 8)
    val stopped: SharedFlow<Int> = _stopped
    fun emitStopped(taskId: Int) {
        _stopped.tryEmit(taskId)
    }
}

object NotificationHelper {
    const val CHANNEL_ID = "nudge_tasks"
    const val FOCUS_CHANNEL_ID = "nudge_focus"
    const val ALARM_CHANNEL_ID = "nudge_alarms"
    private const val PREFS = "nudge_prefs"
    const val KEY_REMINDERS = "reminders_enabled"
    const val EXTRA_TASK_ID = "task_id"
    const val EXTRA_TITLE = "task_title"
    const val EXTRA_DUE = "task_due"
    const val EXTRA_SUBJECT = "task_subject"
    const val ACTION_DONE = "com.example.nudgev1.alarm.DONE"
    const val ACTION_SNOOZE = "com.example.nudgev1.alarm.SNOOZE"
    const val ACTION_STOP = "com.example.nudgev1.alarm.STOP"
    const val ACTION_TIMEOUT = "com.example.nudgev1.alarm.TIMEOUT"
    const val SNOOZE_MINUTES = 10
    const val PREVIEW_ALARM_ID = 0
    private const val RING_MINUTES = 10
    private const val FOCUS_NOTIFICATION_ID = 7_000_001
    private const val TEST_NOTIFICATION_ID = 7_000_002
    private val AlarmVibration = longArrayOf(0, 700, 500, 700, 500, 700, 1200)

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Reminders before your tasks and deadlines are due"
                }
            )
            manager.createNotificationChannel(
                NotificationChannel(ALARM_CHANNEL_ID, "Due alarms", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Rings like an alarm clock when a task with an alarm is due"
                    setSound(
                        alarmSound(),
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    enableVibration(true)
                    vibrationPattern = AlarmVibration
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setBypassDnd(true)
                }
            )
            manager.createNotificationChannel(
                NotificationChannel(FOCUS_CHANNEL_ID, "Focus timer", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Tells you when a focus session or break ends"
                }
            )
        }
    }

    fun remindersEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_REMINDERS, true)

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun show(context: Context, id: Int, channel: String, title: String, text: String) {
        createNotificationChannel(context)
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2B4CFF.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .build()
        try {
            val manager = NotificationManagerCompat.from(context)
            if (manager.areNotificationsEnabled()) manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Notification permission was not granted.
        }
    }

    fun canNotify(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun sendTest(context: Context) = show(
        context,
        TEST_NOTIFICATION_ID,
        CHANNEL_ID,
        "Nudge reminders are on",
        "This is how your task reminders will look. You're all set!"
    )

    fun showFocusDone(context: Context, title: String, text: String) =
        show(context, FOCUS_NOTIFICATION_ID, FOCUS_CHANNEL_ID, title, text)

    // --- scheduling ----------------------------------------------------------

    private fun taskExtras(intent: Intent, taskId: Int, title: String?, due: Long, subject: String?) = intent.apply {
        putExtra(EXTRA_TASK_ID, taskId)
        if (title != null) putExtra(EXTRA_TITLE, title)
        putExtra(EXTRA_DUE, due)
        if (subject != null) putExtra(EXTRA_SUBJECT, subject)
    }

    private fun reminderIntent(context: Context, task: Task?, taskId: Int): PendingIntent {
        val intent = taskExtras(Intent(context, TaskReminderReceiver::class.java), taskId, task?.title, task?.dueAt ?: 0L, null)
        return PendingIntent.getBroadcast(context, taskId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun alarmIntent(context: Context, taskId: Int, title: String?, due: Long, subject: String?): PendingIntent {
        val intent = taskExtras(Intent(context, TaskAlarmReceiver::class.java), taskId, title, due, subject)
        return PendingIntent.getBroadcast(context, taskId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun actionIntent(context: Context, action: String, taskId: Int, title: String, due: Long, subject: String): PendingIntent {
        val intent = taskExtras(Intent(context, AlarmActionReceiver::class.java), taskId, title, due, subject)
        intent.action = action
        return PendingIntent.getBroadcast(context, taskId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun alarmManager(context: Context) = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    private fun canExact(alarmManager: AlarmManager) =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    private fun setExact(alarmManager: AlarmManager, trigger: Long, pending: PendingIntent) {
        try {
            if (canExact(alarmManager)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, trigger, 60_000L, pending)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    /** Alarm-clock alarms are the most reliable kind and show the alarm icon in the status bar. */
    private fun setAlarmClock(context: Context, alarmManager: AlarmManager, trigger: Long, pending: PendingIntent) {
        try {
            if (canExact(alarmManager)) {
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(trigger, openAppIntent(context)), pending)
            } else {
                setExact(alarmManager, trigger, pending)
            }
        } catch (_: SecurityException) {
            setExact(alarmManager, trigger, pending)
        }
    }

    fun schedule(context: Context, task: Task) {
        val alarmManager = alarmManager(context) ?: return
        val now = System.currentTimeMillis()
        val enabled = remindersEnabled(context) && !task.isCompleted
        val remindAt = if (enabled) taskReminderTrigger(task, now) else null
        val alarmAt = if (enabled) alarmTrigger(task, now) else null
        if (remindAt == null) {
            alarmManager.cancel(reminderIntent(context, null, task.id))
        } else {
            setExact(alarmManager, remindAt, reminderIntent(context, task, task.id))
        }
        if (alarmAt == null) {
            alarmManager.cancel(alarmIntent(context, task.id, null, 0L, null))
        } else {
            setAlarmClock(context, alarmManager, alarmAt, alarmIntent(context, task.id, task.title, alarmAt, task.subject))
        }
    }

    /** Cancels everything for a task: its reminder, its due alarm and an alarm that is ringing right now. */
    fun cancel(context: Context, taskId: Int) {
        val alarmManager = alarmManager(context) ?: return
        alarmManager.cancel(reminderIntent(context, null, taskId))
        alarmManager.cancel(alarmIntent(context, taskId, null, 0L, null))
        stopAlarm(context, taskId)
    }

    suspend fun rescheduleAll(context: Context) {
        val tasks = AppDatabase.getDatabase(context).taskDao().getTasksWithReminders()
        tasks.forEach { schedule(context, it) }
    }

    fun onReminder(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, 0)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "A task"
        val due = intent.getLongExtra(EXTRA_DUE, 0L)
        val text = if (due > 0L) {
            val whenText = relativeDue(due, ZonedDateTime.now())
            if (whenText == "Overdue") "It's due now. You've got this!" else "Due $whenText. You've got this!"
        } else {
            "Don't forget about it!"
        }
        show(context, taskId, CHANNEL_ID, title, text)
    }

    // --- due alarm -----------------------------------------------------------

    fun alarmSound(): Uri =
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

    fun alarmNotificationId(taskId: Int): Int = 30_000_000 + taskId

    /** On Android 14+ the full-screen alarm page needs special access; without it the alarm still rings as a banner. */
    fun canShowAlarmScreen(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 34) return true
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return manager.canUseFullScreenIntent()
    }

    fun alarmScreenIntent(context: Context, taskId: Int, title: String, due: Long, subject: String): Intent =
        taskExtras(Intent(context, AlarmActivity::class.java), taskId, title, due, subject).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
        }

    /** Starts ringing: a looping alarm-sound notification that opens the full-screen alarm page. */
    fun ringAlarm(context: Context, taskId: Int, title: String, due: Long, subject: String) {
        createNotificationChannel(context)
        val screen = PendingIntent.getActivity(
            context, taskId, alarmScreenIntent(context, taskId, title, due, subject),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val whenText = if (due > 0L) "Due ${formatTime(due)}" else "Due now"
        val text = listOf(whenText, subject.trim()).filter { it.isNotEmpty() }.joinToString(" · ")
        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2B4CFF.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(screen, true)
            .setContentIntent(screen)
            .setDeleteIntent(actionIntent(context, ACTION_STOP, taskId, title, due, subject))
            .addAction(0, "Done", actionIntent(context, ACTION_DONE, taskId, title, due, subject))
            .addAction(0, "Snooze $SNOOZE_MINUTES min", actionIntent(context, ACTION_SNOOZE, taskId, title, due, subject))
            .addAction(0, "Stop", actionIntent(context, ACTION_STOP, taskId, title, due, subject))
            .setSound(alarmSound(), AudioManager.STREAM_ALARM)
            .setVibrate(AlarmVibration)
            .build()
        notification.flags = notification.flags or Notification.FLAG_INSISTENT
        try {
            NotificationManagerCompat.from(context).notify(alarmNotificationId(taskId), notification)
        } catch (_: SecurityException) {
            return
        }
        // Stop ringing on its own after a while, so a phone left on a desk doesn't ring all day.
        val alarmManager = alarmManager(context) ?: return
        setExact(
            alarmManager,
            System.currentTimeMillis() + RING_MINUTES * 60_000L,
            actionIntent(context, ACTION_TIMEOUT, taskId, title, due, subject)
        )
    }

    /** Silences a ringing alarm and closes its alarm page. */
    fun stopAlarm(context: Context, taskId: Int) {
        NotificationManagerCompat.from(context).cancel(alarmNotificationId(taskId))
        alarmManager(context)?.cancel(actionIntent(context, ACTION_TIMEOUT, taskId, "", 0L, ""))
        AlarmEvents.emitStopped(taskId)
    }

    fun snoozeAlarm(context: Context, taskId: Int, title: String, due: Long, subject: String) {
        stopAlarm(context, taskId)
        if (taskId == PREVIEW_ALARM_ID) return
        val alarmManager = alarmManager(context) ?: return
        setAlarmClock(
            context,
            alarmManager,
            snoozeUntil(System.currentTimeMillis(), SNOOZE_MINUTES),
            alarmIntent(context, taskId, title, due, subject)
        )
    }

    /** Marks the task done from the alarm, the same way ticking it in the app does. */
    suspend fun completeFromAlarm(context: Context, taskId: Int) {
        stopAlarm(context, taskId)
        if (taskId == PREVIEW_ALARM_ID) return
        val task = AppDatabase.getDatabase(context).taskDao().getTask(taskId) ?: return
        markTaskDone(context, task)
        NudgeWidget.refresh(context)
    }

    /** Swaps an alarm that rang for a long time for a quiet "missed" note. */
    fun onAlarmTimeout(context: Context, taskId: Int, title: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val stillRinging = manager.activeNotifications.any { it.id == alarmNotificationId(taskId) }
        if (!stillRinging) return
        stopAlarm(context, taskId)
        if (taskId == PREVIEW_ALARM_ID) return
        createNotificationChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2B4CFF.toInt())
            .setContentTitle("Missed alarm: $title")
            .setContentText("It was due a little while ago. Open Nudge to catch up.")
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setSilent(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(taskId, notification)
        } catch (_: SecurityException) {
            // Notification permission was not granted.
        }
    }

    /** Rings a sample alarm right away so you can hear and see it. */
    fun previewAlarm(context: Context) {
        val due = System.currentTimeMillis()
        val title = "Sample task"
        val subject = "This is how a due alarm looks"
        ringAlarm(context, PREVIEW_ALARM_ID, title, due, subject)
        runCatching { context.startActivity(alarmScreenIntent(context, PREVIEW_ALARM_ID, title, due, subject)) }
    }

    fun onAlarm(context: Context, intent: Intent) {
        if (!remindersEnabled(context)) return
        ringAlarm(
            context,
            intent.getIntExtra(EXTRA_TASK_ID, 0),
            intent.getStringExtra(EXTRA_TITLE) ?: "A task",
            intent.getLongExtra(EXTRA_DUE, 0L),
            intent.getStringExtra(EXTRA_SUBJECT) ?: ""
        )
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.onReminder(context, intent)
    }
}

class TaskAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.onAlarm(context, intent)
    }
}

class AlarmActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra(NotificationHelper.EXTRA_TASK_ID, 0)
        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "A task"
        val due = intent.getLongExtra(NotificationHelper.EXTRA_DUE, 0L)
        val subject = intent.getStringExtra(NotificationHelper.EXTRA_SUBJECT) ?: ""
        when (intent.action) {
            NotificationHelper.ACTION_STOP -> NotificationHelper.stopAlarm(context, taskId)
            NotificationHelper.ACTION_SNOOZE -> NotificationHelper.snoozeAlarm(context, taskId, title, due, subject)
            NotificationHelper.ACTION_TIMEOUT -> NotificationHelper.onAlarmTimeout(context, taskId, title)
            NotificationHelper.ACTION_DONE -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        NotificationHelper.completeFromAlarm(context.applicationContext, taskId)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != "android.intent.action.TIME_SET" && action != "android.intent.action.TIMEZONE_CHANGED"
        ) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                NotificationHelper.rescheduleAll(context.applicationContext)
            } finally {
                pending.finish()
            }
        }
    }
}
