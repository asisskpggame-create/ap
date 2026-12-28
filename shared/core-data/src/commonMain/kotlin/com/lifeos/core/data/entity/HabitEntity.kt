package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.ColumnInfo
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.lifeos.core.domain.model.Habit
import com.lifeos.core.domain.model.HabitCheckIn
import com.lifeos.core.domain.model.HabitId
import com.lifeos.core.domain.model.TaskCategory
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate

/** Room row for [Habit] (table `habits`). No streak / completedToday is stored: they derive from check-ins (P4-2). */
@Entity(tableName = "habits")
@kotlinx.serialization.Serializable
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startDate: String,
    val category: String,
    val isArchived: Boolean,
    @ColumnInfo(defaultValue = "127") val weekdayMask: Int = 127,
    val topicId: String? = null,
    @ColumnInfo(defaultValue = "1") val target: Int = 1,
    @ColumnInfo(defaultValue = "'بار'") val unit: String = "بار",
)

/**
 * One done-day (table `habit_check_ins`). The composite primary key (habitId, date) is what guarantees at most one
 * check-in per habit per day. Deleted together with its habit.
 */
@Entity(
    tableName = "habit_check_ins",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habitId")],
)
@kotlinx.serialization.Serializable
data class HabitCheckInEntity(
    val habitId: String,
    val date: String,
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id.value,
    title = title,
    startDate = startDate.toString(),
    category = category.name,
    isArchived = isArchived,
    weekdayMask = weekdays.sumOf { 1 shl it },
    topicId = topicId?.value,
    target = target, unit = unit,
)

fun HabitEntity.toDomain(): Habit = Habit(
    id = HabitId(id),
    title = title,
    startDate = LocalDate.parse(startDate),
    category = TaskCategory.valueOf(category),
    isArchived = isArchived,
    weekdays = (0..6).filterTo(mutableSetOf()) { weekdayMask and (1 shl it) != 0 },
    topicId = topicId?.let(::TopicId),
    target = target, unit = unit,
)

fun HabitCheckIn.toEntity(): HabitCheckInEntity = HabitCheckInEntity(habitId.value, date.toString())

fun HabitCheckInEntity.toDomain(): HabitCheckIn = HabitCheckIn(HabitId(habitId), LocalDate.parse(date))
