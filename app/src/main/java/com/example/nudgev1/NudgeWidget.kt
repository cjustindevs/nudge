package com.example.nudgev1

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.nudgev1.data.AppDatabase
import com.example.nudgev1.data.ClassSchedule
import com.example.nudgev1.data.Task
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val WidgetBlue = Color(0xFF2B4CFF)
private val WidgetYellow = Color(0xFFFFD84D)
private val WidgetInk = Color(0xFF2E1C15)
private val White = Color.White
private val WhiteSoft = Color(0x26FFFFFF)

private data class WidgetData(
    val remainingToday: Int,
    val tasks: List<Task>,
    val nextClass: Pair<ClassSchedule, LocalDateTime>?,
    val now: ZonedDateTime
)

class NudgeWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(
        setOf(DpSize(180.dp, 110.dp), DpSize(250.dp, 110.dp), DpSize(250.dp, 160.dp), DpSize(250.dp, 260.dp))
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = AppDatabase.getDatabase(context)
        val tasks = db.taskDao().getAllTasksOnce()
        val classes = db.classDao().getAllClassesOnce()
        val now = ZonedDateTime.now()
        val active = setOf(TaskGroup.TODAY, TaskGroup.OVERDUE)
        val data = WidgetData(
            remainingToday = tasks.count { groupOf(it, now) in active },
            tasks = widgetTasks(tasks, now, limit = 5),
            nextClass = nextClass(classes, now.toLocalDateTime()),
            now = now
        )
        provideContent { WidgetContent(data) }
    }

    companion object {
        suspend fun refresh(context: Context) {
            runCatching { NudgeWidget().updateAll(context) }
        }

        fun requestPin(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            return manager.requestPinAppWidget(ComponentName(context, NudgeWidgetReceiver::class.java), null, null)
        }
    }
}

class NudgeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NudgeWidget()
}

private fun categoryColor(category: String): Color = when (category) {
    "Exam" -> Color(0xFFFF8A8A)
    "Project" -> Color(0xFF7FE0BE)
    "Personal" -> Color(0xFFC4B6FF)
    else -> WidgetYellow
}

@Composable
private fun WidgetContent(data: WidgetData) {
    val size = LocalSize.current
    val rows = when {
        size.height >= 260.dp -> 5
        size.height >= 160.dp -> 3
        else -> 1
    }
    val wide = size.width >= 240.dp
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(26.dp)
            .background(WidgetBlue)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                provider = ImageProvider(R.drawable.nudge_mark),
                contentDescription = "Nudge",
                colorFilter = ColorFilter.tint(ColorProvider(White)),
                modifier = GlanceModifier.size(20.dp)
            )
            Spacer(GlanceModifier.width(8.dp))
            Text(
                text = if (data.remainingToday == 0) "All clear today" else "${data.remainingToday} left today",
                style = TextStyle(color = ColorProvider(White), fontSize = 15.sp, fontWeight = FontWeight.Bold),
                modifier = GlanceModifier.defaultWeight()
            )
            if (wide) {
                Text(
                    text = data.now.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)),
                    style = TextStyle(color = ColorProvider(Color(0xCCFFFFFF)), fontSize = 12.sp)
                )
            }
        }
        Spacer(GlanceModifier.height(10.dp))

        if (data.tasks.isEmpty()) {
            Text(
                text = "Nothing pending. Tap to plan something new.",
                style = TextStyle(color = ColorProvider(Color(0xE6FFFFFF)), fontSize = 13.sp)
            )
        } else {
            data.tasks.take(rows).forEach { task ->
                TaskLine(task, data.now)
                Spacer(GlanceModifier.height(6.dp))
            }
        }

        data.nextClass?.let { (cls, start) ->
            if (rows > 1) {
                Spacer(GlanceModifier.defaultWeight())
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(14.dp)
                        .background(WidgetYellow)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Next: ${cls.subjectName}",
                        style = TextStyle(color = ColorProvider(WidgetInk), fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    val end = start.toLocalDate().atStartOfDay().plusMinutes(cls.endMinutes.toLong())
                    Text(
                        text = classCountdown(start, end, data.now.toLocalDateTime()),
                        style = TextStyle(color = ColorProvider(WidgetInk), fontSize = 12.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskLine(task: Task, now: ZonedDateTime) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(14.dp)
            .background(WhiteSoft)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = GlanceModifier
                .size(width = 4.dp, height = 18.dp)
                .cornerRadius(2.dp)
                .background(categoryColor(task.category))
        ) {}
        Spacer(GlanceModifier.width(8.dp))
        Text(
            text = task.title,
            style = TextStyle(color = ColorProvider(White), fontSize = 13.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight()
        )
        task.dueAt?.let { due ->
            val overdue = due < now.toInstant().toEpochMilli()
            Box(
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(if (overdue) Color(0xFFFFE1E1) else WidgetYellow)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = relativeDue(due, now),
                    style = TextStyle(
                        color = ColorProvider(if (overdue) Color(0xFFC62828) else WidgetInk),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
