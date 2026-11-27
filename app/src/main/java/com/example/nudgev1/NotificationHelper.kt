package com.example.nudgev1

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

fun reminderTrigger(dueAt: Long?, reminderMinutes: Int?, now: Long): Long? {
    if (dueAt == null || reminderMinutes == null || dueAt <= now) return null
    val trigger = dueAt - reminderMinutes * 60_000L
    return if (trigger <= now) dueAt else trigger
}

object NotificationHelper {
    const val CHANNEL_ID = "nudge_tasks"
    const val FOCUS_CHANNEL_ID = "nudge_focus"
    private const val PREFS = "nudge_prefs"
    const val KEY_REMINDERS = "reminders_enabled"
    private const val EXTRA_TASK_ID = "task_id"
    private const val EXTRA_TITLE = "task_title"
    private const val EXTRA_DUE = "task_due"
    private const val FOCUS_NOTIFICATION_ID = 7_000_001
    private const val TEST_NOTIFICATION_ID = 7_000_002

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Reminders before your tasks and deadlines are due"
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
        "🔔 Nudge reminders are on",
        "This is how your task reminders will look. You're all set!"
    )

    fun showFocusDone(context: Context, title: String, text: String) =
        show(context, FOCUS_NOTIFICATION_ID, FOCUS_CHANNEL_ID, title, text)

    private fun reminderIntent(context: Context, task: Task?, taskId: Int): PendingIntent {
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            if (task != null) {
                putExtra(EXTRA_TITLE, task.title)
                putExtra(EXTRA_DUE, task.dueAt ?: 0L)
            }
        }
        return PendingIntent.getBroadcast(
            context, taskId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, task: Task) {
        val trigger = reminderTrigger(task.dueAt, task.reminderMinutes, System.currentTimeMillis())
        if (task.isCompleted || trigger == null || !remindersEnabled(context)) {
            cancel(context, task.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = reminderIntent(context, task, task.id)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, trigger, 60_000L, pending)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    fun cancel(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(reminderIntent(context, null, taskId))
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
        show(context, taskId, CHANNEL_ID, "⏰ $title", text)
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.onReminder(context, intent)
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
