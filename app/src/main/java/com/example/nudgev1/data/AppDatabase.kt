package com.example.nudgev1.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nudgev1.parseLegacyDeadline
import com.example.nudgev1.parseLegacyTime
import java.time.ZoneId

@Database(
    entities = [Task::class, Subtask::class, UserStats::class, ClassSchedule::class, ChatEntry::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun classDao(): ClassDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nudge_database"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigrationFrom(true, 1, 2)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val zone = ZoneId.systemDefault()
                val oldTasks = readRows(db, "tasks")
                val oldClasses = readRows(db, "classes")
                val oldStats = readRows(db, "user_stats")

                db.execSQL("DROP TABLE IF EXISTS `tasks`")
                db.execSQL("DROP TABLE IF EXISTS `classes`")
                db.execSQL("DROP TABLE IF EXISTS `user_stats`")
                createV4Tables(db)

                for (row in oldTasks) {
                    val v = ContentValues()
                    row["id"]?.let { v.put("id", it.toLongOrNull()) }
                    v.put("title", row["title"] ?: "Untitled")
                    v.put("subject", row["subject"] ?: "")
                    v.put("category", row["category"] ?: "Assignment")
                    v.put("priority", row["priority"] ?: "Medium")
                    parseLegacyDeadline(row["deadline"] ?: "", zone)?.let { v.put("dueAt", it) }
                    v.put("isCompleted", row["isCompleted"]?.toIntOrNull() ?: 0)
                    v.put("studyDuration", row["studyDuration"]?.toLongOrNull() ?: 0L)
                    db.insert("tasks", SQLiteDatabase.CONFLICT_REPLACE, v)
                }
                for (row in oldClasses) {
                    val v = ContentValues()
                    row["id"]?.let { v.put("id", it.toLongOrNull()) }
                    v.put("subjectName", row["subjectName"] ?: "Class")
                    v.put("room", row["room"] ?: "")
                    val start = parseLegacyTime(row["startTime"] ?: "") ?: 480
                    val end = parseLegacyTime(row["endTime"] ?: "")?.takeIf { it > start } ?: (start + 90)
                    v.put("startMinutes", start)
                    v.put("endMinutes", end)
                    v.put("days", ClassSchedule.WEEKDAYS)
                    v.put("colorIndex", 0)
                    db.insert("classes", SQLiteDatabase.CONFLICT_REPLACE, v)
                }
                for (row in oldStats) {
                    val v = ContentValues()
                    v.put("id", 1)
                    v.put("currentStreak", row["currentStreak"]?.toIntOrNull() ?: 0)
                    v.put("longestStreak", row["longestStreak"]?.toIntOrNull() ?: 0)
                    v.put("totalTasksCompleted", row["totalTasksCompleted"]?.toIntOrNull() ?: 0)
                    v.put("totalFocusMinutes", 0L)
                    db.insert("user_stats", SQLiteDatabase.CONFLICT_REPLACE, v)
                }
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `repeat` TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `alarm` INTEGER NOT NULL DEFAULT 0")
            }
        }

        private fun createV4Tables(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `subject` TEXT NOT NULL, `category` TEXT NOT NULL, `priority` TEXT NOT NULL, `dueAt` INTEGER, `reminderMinutes` INTEGER, `isCompleted` INTEGER NOT NULL, `completedAt` INTEGER, `studyDuration` INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `subtasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `taskId` INTEGER NOT NULL, `title` TEXT NOT NULL, `done` INTEGER NOT NULL, `position` INTEGER NOT NULL, FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_subtasks_taskId` ON `subtasks` (`taskId`)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `user_stats` (`id` INTEGER NOT NULL, `currentStreak` INTEGER NOT NULL, `longestStreak` INTEGER NOT NULL, `totalTasksCompleted` INTEGER NOT NULL, `lastActiveDay` INTEGER, `totalFocusMinutes` INTEGER NOT NULL, PRIMARY KEY(`id`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `classes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `subjectName` TEXT NOT NULL, `room` TEXT NOT NULL, `startMinutes` INTEGER NOT NULL, `endMinutes` INTEGER NOT NULL, `days` INTEGER NOT NULL, `colorIndex` INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `chat_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `text` TEXT NOT NULL, `isUser` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
        }

        private fun readRows(db: SupportSQLiteDatabase, table: String): List<Map<String, String?>> {
            val rows = mutableListOf<Map<String, String?>>()
            val cursor: Cursor = try {
                db.query("SELECT * FROM `$table`")
            } catch (_: Exception) {
                return rows
            }
            cursor.use { c ->
                while (c.moveToNext()) {
                    val row = HashMap<String, String?>()
                    for (i in 0 until c.columnCount) {
                        row[c.getColumnName(i)] = if (c.isNull(i)) null else c.getString(i)
                    }
                    rows += row
                }
            }
            return rows
        }
    }
}
