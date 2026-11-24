package com.example.nudgev1

import com.example.nudgev1.data.ClassSchedule
import com.example.nudgev1.data.Task
import com.example.nudgev1.data.UserStats
import com.example.nudgev1.weather.HourSlot
import com.example.nudgev1.weather.rainDuringClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

class LogicTest {

    private val utc: ZoneId = ZoneOffset.UTC

    private fun millis(y: Int, mo: Int, d: Int, h: Int, mi: Int): Long =
        LocalDateTime.of(y, mo, d, h, mi).atZone(utc).toInstant().toEpochMilli()

    private fun zdt(y: Int, mo: Int, d: Int, h: Int, mi: Int): ZonedDateTime =
        LocalDateTime.of(y, mo, d, h, mi).atZone(utc)

    private fun task(dueAt: Long?, done: Boolean = false, completedAt: Long? = null) =
        Task(title = "t", subject = "s", category = "Assignment", dueAt = dueAt, isCompleted = done, completedAt = completedAt)

    private fun cls(start: Int, end: Int, vararg days: DayOfWeek) = ClassSchedule(
        subjectName = "C$start", room = "R", startMinutes = start, endMinutes = end,
        days = days.fold(0) { acc, d -> acc or dayBit(d) }
    )

    // --- legacy parsing (migration) ---

    @Test
    fun parseLegacyDeadline_dateTime() {
        assertEquals(millis(2026, 11, 24, 23, 59), parseLegacyDeadline("11/24/2026 11:59 PM", utc))
    }

    @Test
    fun parseLegacyDeadline_dateOnly() {
        assertEquals(millis(2026, 11, 24, 23, 59), parseLegacyDeadline("11/24/2026", utc))
    }

    @Test
    fun parseLegacyDeadline_24hour() {
        assertEquals(millis(2026, 10, 19, 11, 36), parseLegacyDeadline("10/19/2026 11:36", utc))
        assertEquals(millis(2026, 10, 19, 18, 5), parseLegacyDeadline("10/19/2026 18:05", utc))
    }

    @Test
    fun parseLegacyDeadline_garbage_isNull() {
        assertNull(parseLegacyDeadline("No deadline", utc))
        assertNull(parseLegacyDeadline("tomorrow", utc))
        assertNull(parseLegacyDeadline("", utc))
    }

    @Test
    fun parseLegacyTime_am_pm() {
        assertEquals(480, parseLegacyTime("8:00 AM"))
        assertEquals(810, parseLegacyTime("1:30 PM"))
        assertEquals(720, parseLegacyTime("12:00 PM"))
        assertEquals(15, parseLegacyTime("12:15 AM"))
        assertEquals(570, parseLegacyTime(" 9:30 am "))
    }

    @Test
    fun parseLegacyTime_bad_isNull() {
        assertNull(parseLegacyTime("morning"))
        assertNull(parseLegacyTime("25:00 PM"))
        assertNull(parseLegacyTime(""))
    }

    // --- grouping ---

    @Test
    fun groupOf_noDue_isNoDate() {
        assertEquals(TaskGroup.NO_DATE, groupOf(task(null), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun groupOf_pastDue_isOverdue() {
        assertEquals(TaskGroup.OVERDUE, groupOf(task(millis(2026, 11, 24, 9, 0)), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun groupOf_laterToday_isToday() {
        assertEquals(TaskGroup.TODAY, groupOf(task(millis(2026, 11, 24, 23, 59)), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun groupOf_tomorrow_isUpcoming() {
        assertEquals(TaskGroup.UPCOMING, groupOf(task(millis(2026, 11, 25, 8, 0)), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun groupOf_completed_isDone() {
        assertEquals(TaskGroup.DONE, groupOf(task(millis(2026, 11, 20, 9, 0), done = true), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun isDueToday_onlySameLocalDate() {
        val now = zdt(2026, 11, 24, 10, 0)
        assertTrue(isDueToday(task(millis(2026, 11, 24, 8, 0)), now))
        assertFalse(isDueToday(task(millis(2026, 11, 25, 0, 30)), now))
        assertFalse(isDueToday(task(null), now))
    }

    // --- streak ---

    private val day = 20_000L

    @Test
    fun streak_sameDayTwice_countsOnce() {
        val once = applyCompletion(UserStats(), day)
        val twice = applyCompletion(once, day)
        assertEquals(1, twice.currentStreak)
        assertEquals(2, twice.totalTasksCompleted)
    }

    @Test
    fun streak_nextDay_increments() {
        val s = applyCompletion(applyCompletion(UserStats(), day), day + 1)
        assertEquals(2, s.currentStreak)
        assertEquals(2, s.longestStreak)
        assertEquals(day + 1, s.lastActiveDay)
    }

    @Test
    fun streak_gap_resetsToOne() {
        val s = UserStats(currentStreak = 5, longestStreak = 5, totalTasksCompleted = 9, lastActiveDay = day)
        val after = applyCompletion(s, day + 3)
        assertEquals(1, after.currentStreak)
        assertEquals(5, after.longestStreak)
    }

    @Test
    fun visibleStreak_afterGap_isZero() {
        val s = UserStats(currentStreak = 4, longestStreak = 4, lastActiveDay = day)
        assertEquals(4, visibleStreak(s, day))
        assertEquals(4, visibleStreak(s, day + 1))
        assertEquals(0, visibleStreak(s, day + 2))
        assertEquals(0, visibleStreak(UserStats(), day))
    }

    // --- classes ---

    @Test
    fun nextClass_picksSoonestTodayOrLater() {
        // 2026-11-23 is a Monday
        val now = LocalDateTime.of(2026, 11, 23, 8, 0)
        val mon9 = cls(540, 630, DayOfWeek.MONDAY)
        val tue7 = cls(420, 480, DayOfWeek.TUESDAY)
        val result = nextClass(listOf(tue7, mon9), now)
        assertEquals(mon9, result?.first)
        assertEquals(LocalDateTime.of(2026, 11, 23, 9, 0), result?.second)
    }

    @Test
    fun nextClass_skipsDaysNotScheduled() {
        val now = LocalDateTime.of(2026, 11, 23, 12, 0) // Monday noon
        val fri = cls(480, 570, DayOfWeek.FRIDAY)
        val result = nextClass(listOf(fri), now)
        assertEquals(LocalDateTime.of(2026, 11, 27, 8, 0), result?.second)
    }

    @Test
    fun nextClass_inProgress_returnedWithItsStart() {
        val now = LocalDateTime.of(2026, 11, 23, 9, 15)
        val mon9 = cls(540, 630, DayOfWeek.MONDAY)
        val result = nextClass(listOf(mon9), now)
        assertEquals(LocalDateTime.of(2026, 11, 23, 9, 0), result?.second)
    }

    @Test
    fun nextClass_none_isNull() {
        assertNull(nextClass(emptyList(), LocalDateTime.of(2026, 11, 23, 9, 15)))
    }

    // --- reminders ---

    @Test
    fun reminderTrigger_oneHourBefore() {
        val due = millis(2026, 11, 24, 23, 59)
        assertEquals(due - 60 * 60_000L, reminderTrigger(due, 60, millis(2026, 11, 24, 10, 0)))
    }

    @Test
    fun reminderTrigger_inPast_isNull() {
        val due = millis(2026, 11, 24, 10, 10)
        assertNull(reminderTrigger(due, 60, millis(2026, 11, 24, 10, 0)))
    }

    @Test
    fun reminderTrigger_noDue_isNull() {
        assertNull(reminderTrigger(null, 60, 0L))
        assertNull(reminderTrigger(millis(2026, 11, 24, 10, 10), null, 0L))
    }

    // --- relative due text ---

    @Test
    fun relativeDue_hoursLeft() {
        assertEquals("2h left", relativeDue(millis(2026, 11, 24, 12, 0), zdt(2026, 11, 24, 10, 0)))
        assertEquals("in 25 min", relativeDue(millis(2026, 11, 24, 10, 25), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun relativeDue_tomorrow() {
        assertEquals("Tomorrow 9:00 AM", relativeDue(millis(2026, 11, 25, 9, 0), zdt(2026, 11, 24, 10, 0)))
    }

    @Test
    fun relativeDue_overdueDays() {
        assertEquals("Overdue 2d", relativeDue(millis(2026, 11, 22, 9, 0), zdt(2026, 11, 24, 10, 0)))
        assertEquals("Overdue", relativeDue(millis(2026, 11, 24, 9, 0), zdt(2026, 11, 24, 10, 0)))
    }

    // --- calendar ---

    @Test
    fun monthCells_nov2026_startsSunday() {
        val cells = monthCells(YearMonth.of(2026, 11))
        assertEquals(LocalDate.of(2026, 11, 1), cells[0])
        assertEquals(35, cells.size)
        assertEquals(LocalDate.of(2026, 11, 30), cells[29])
        assertNull(cells[30])
    }

    @Test
    fun monthCells_leadingBlanks() {
        val cells = monthCells(YearMonth.of(2026, 12)) // Dec 1 2026 is a Tuesday
        assertNull(cells[0])
        assertNull(cells[1])
        assertEquals(LocalDate.of(2026, 12, 1), cells[2])
        assertEquals(0, cells.size % 7)
    }

    // --- weather ---

    @Test
    fun rainDuringClass_overlap_found() {
        val today = LocalDate.of(2026, 11, 23) // Monday
        val lab = cls(15 * 60, 17 * 60, DayOfWeek.MONDAY)
        val slots = listOf(
            HourSlot(millis(2026, 11, 23, 12, 0), 31, "01d", 10, rainy = false),
            HourSlot(millis(2026, 11, 23, 15, 0), 28, "10d", 70, rainy = true)
        )
        val hit = rainDuringClass(slots, listOf(lab), today, utc)
        assertEquals(lab, hit?.second)
        assertEquals(slots[1], hit?.first)
    }

    @Test
    fun rainDuringClass_noRain_null() {
        val today = LocalDate.of(2026, 11, 23)
        val lab = cls(15 * 60, 17 * 60, DayOfWeek.MONDAY)
        val slots = listOf(HourSlot(millis(2026, 11, 23, 15, 0), 30, "01d", 10, rainy = false))
        assertNull(rainDuringClass(slots, listOf(lab), today, utc))
    }

    @Test
    fun rainDuringClass_classNotToday_null() {
        val today = LocalDate.of(2026, 11, 23)
        val tueLab = cls(15 * 60, 17 * 60, DayOfWeek.TUESDAY)
        val slots = listOf(HourSlot(millis(2026, 11, 23, 15, 0), 28, "10d", 80, rainy = true))
        assertNull(rainDuringClass(slots, listOf(tueLab), today, utc))
    }

    // --- badges ---

    @Test
    fun earnedBadges_thresholds() {
        assertEquals(emptySet<Badge>(), earnedBadges(UserStats(), emptyList()))
        val stats = UserStats(longestStreak = 7, totalTasksCompleted = 50, totalFocusMinutes = 600)
        val early = task(millis(2026, 11, 26, 9, 0), done = true, completedAt = millis(2026, 11, 24, 9, 0))
        assertEquals(Badge.values().toSet(), earnedBadges(stats, listOf(early)))
        val almost = UserStats(longestStreak = 6, totalTasksCompleted = 1, totalFocusMinutes = 599)
        val late = task(millis(2026, 11, 24, 9, 0), done = true, completedAt = millis(2026, 11, 24, 8, 0))
        assertEquals(setOf(Badge.FIRST_STEP), earnedBadges(almost, listOf(late)))
    }
}
