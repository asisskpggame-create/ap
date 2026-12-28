package com.lifeos.core.data.repository

import com.lifeos.core.data.dao.HabitDao
import com.lifeos.core.data.dao.ReminderDao
import com.lifeos.core.data.entity.HabitCheckInEntity
import com.lifeos.core.data.entity.HabitEntity
import com.lifeos.core.data.entity.ReminderEntity

/**
 * In-memory habit + check-in tables. [insertCheckIn] throws on a duplicate (habitId, date) or an unknown habit,
 * like the composite primary key and the foreign key do, so the repository cannot rely on the fake being lenient.
 */
class FakeHabitDao(var failWith: Exception? = null) : HabitDao {
    val habitRows = linkedMapOf<String, HabitEntity>()
    val checkInRows = mutableListOf<HabitCheckInEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(habit: HabitEntity) {
        check()
        require(habit.id !in habitRows) { "constraint" }
        habitRows[habit.id] = habit
    }
    override suspend fun update(habit: HabitEntity) { check(); habitRows[habit.id] = habit }
    override suspend fun getAll(): List<HabitEntity> { check(); return habitRows.values.sortedBy { it.title } }
    override suspend fun getById(id: String): HabitEntity? { check(); return habitRows[id] }
    override suspend fun archive(id: String) { check(); habitRows[id]?.let { habitRows[id] = it.copy(isArchived = true) } }
    override suspend fun checked(habitId: String, date: String): Boolean {
        check()
        return HabitCheckInEntity(habitId, date) in checkInRows
    }

    override suspend fun insertCheckIn(checkIn: HabitCheckInEntity) {
        check()
        require(checkIn.habitId in habitRows) { "foreign key" }
        require(checkInRows.none { it == checkIn }) { "constraint" }
        checkInRows += checkIn
    }
    override suspend fun deleteCheckIn(habitId: String, date: String) {
        check()
        checkInRows.removeAll { it.habitId == habitId && it.date == date }
    }
    override suspend fun getCheckInsOf(habitId: String): List<HabitCheckInEntity> {
        check()
        return checkInRows.filter { it.habitId == habitId }.sortedBy { it.date }
    }
    override suspend fun getAllCheckIns(): List<HabitCheckInEntity> {
        check()
        return checkInRows.sortedWith(compareBy({ it.habitId }, { it.date }))
    }
}

class FakeReminderDao(var failWith: Exception? = null) : ReminderDao {
    val rows = linkedMapOf<String, ReminderEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(reminder: ReminderEntity) {
        check()
        require(reminder.id !in rows) { "constraint" }
        rows[reminder.id] = reminder
    }
    override suspend fun update(reminder: ReminderEntity) { check(); rows[reminder.id] = reminder }
    override suspend fun getAll(): List<ReminderEntity> {
        check()
        return rows.values.sortedWith(compareBy({ it.triggerAtEpochMillis }, { it.id }))
    }
    override suspend fun getById(id: String): ReminderEntity? { check(); return rows[id] }
    override suspend fun getActive(): List<ReminderEntity> {
        check()
        return getAll().filter { it.isEnabled && it.completedAtEpochMillis == null }
    }
    override suspend fun delete(id: String) { check(); rows.remove(id) }
}
