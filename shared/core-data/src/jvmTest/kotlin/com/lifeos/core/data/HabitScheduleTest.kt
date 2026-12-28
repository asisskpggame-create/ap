package com.lifeos.core.data

import com.lifeos.core.data.repository.HabitRepositoryImpl
import com.lifeos.core.data.repository.RoomTransactionRunner
import com.lifeos.core.domain.model.*
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.*

class HabitScheduleTest {
    @Test fun preservesScheduleLinkAndHistoryThroughEdits() = runTest {
        val db = newInMemoryDatabase()
        try {
            val repo = HabitRepositoryImpl(db.habitDao(), RoomTransactionRunner(db))
            val day = LocalDate(2026, 12, 26)
            val habit = Habit(HabitId("h"), "تمرین", day, weekdays = setOf(0, 2, 6), topicId = TopicId("t"))
            val check = HabitCheckIn(habit.id, day)
            assertTrue(repo.upsert(habit).isSuccess)
            repeat(2) { assertTrue(repo.addCheckIn(check).isSuccess) }
            assertEquals(listOf(habit), repo.getAll().getOrNull())
            val archived = habit.copy(isArchived = true, title = "تمرین روزانه")
            assertTrue(repo.upsert(archived).isSuccess)
            assertEquals(listOf(archived), repo.getAll().getOrNull())
            assertEquals(listOf(check), repo.getAllCheckIns().getOrNull())
            assertTrue(repo.upsert(habit).isSuccess)
            assertTrue(repo.removeCheckIn(check).isSuccess)
            assertEquals(emptyList(), repo.getAllCheckIns().getOrNull())
        } finally {
            db.close()
        }
    }
}
