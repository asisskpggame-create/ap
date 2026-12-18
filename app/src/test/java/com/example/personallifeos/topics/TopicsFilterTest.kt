package com.example.personallifeos.topics

import com.example.personallifeos.data.model.TaskCategory
import com.example.personallifeos.data.model.TaskItem
import com.example.personallifeos.data.model.TaskPriority
import com.example.personallifeos.data.model.TaskStatus
import com.example.personallifeos.data.model.TopicDashboardStats
import com.example.personallifeos.data.model.TopicItem
import com.example.personallifeos.ui.screens.filterAndSortTopics
import org.junit.Assert.assertEquals
import org.junit.Test

class TopicsFilterTest {

    private val activeHigh = TopicItem(
        id = "t1",
        title = "دانشگاه",
        description = "پروژه و تمرین‌های ترم",
        priority = TaskPriority.HIGH,
        tagOrCategory = "تحصیل",
        isActive = true,
        isArchived = false
    )
    private val activeLow = TopicItem(
        id = "t2",
        title = "ورزش",
        description = "برنامه دویدن",
        priority = TaskPriority.LOW,
        tagOrCategory = "سلامت",
        isActive = true,
        isArchived = false
    )
    private val archived = TopicItem(
        id = "t3",
        title = "پروژه قدیمی",
        description = "بایگانی شده",
        priority = TaskPriority.URGENT,
        tagOrCategory = "کار",
        isActive = false,
        isArchived = true
    )

    @Test
    fun activeFilterExcludesArchivedTopics() {
        val result = filterAndSortTopics(listOf(archived, activeLow, activeHigh), "", "ACTIVE")
        assertEquals(listOf("t1", "t2"), result.map { it.id })
    }

    @Test
    fun allFilterPlacesActiveBeforeArchivedAndSortsByPriority() {
        val result = filterAndSortTopics(listOf(archived, activeLow, activeHigh), "", "ALL")
        assertEquals(listOf("t1", "t2", "t3"), result.map { it.id })
    }

    @Test
    fun searchMatchesTitleDescriptionAndCategoryTag() {
        assertEquals(listOf("t1"), filterAndSortTopics(listOf(activeHigh, activeLow, archived), "تحصیل", "ALL").map { it.id })
        assertEquals(listOf("t2"), filterAndSortTopics(listOf(activeHigh, activeLow, archived), "دویدن", "ALL").map { it.id })
        assertEquals(listOf("t3"), filterAndSortTopics(listOf(activeHigh, activeLow, archived), "قدیمی", "ARCHIVED").map { it.id })
    }

    @Test
    fun topicProgressExcludesCancelledTasks() {
        val tasks = listOf(
            TaskItem("1", "انجام‌شده", TaskCategory.WORK, TaskPriority.MEDIUM, completed = true, dueDate = "۱۴۰۵/۰۹/۲۷", topicId = "t1", status = TaskStatus.COMPLETED),
            TaskItem("2", "در حال انجام", TaskCategory.WORK, TaskPriority.MEDIUM, completed = false, dueDate = "۱۴۰۵/۰۹/۲۸", topicId = "t1", status = TaskStatus.IN_PROGRESS),
            TaskItem("3", "لغو شده", TaskCategory.WORK, TaskPriority.LOW, completed = false, dueDate = "۱۴۰۵/۰۹/۲۹", topicId = "t1", status = TaskStatus.CANCELLED)
        )
        val stats = TopicDashboardStats.compute("t1", tasks)
        assertEquals(2, stats.totalTasks)
        assertEquals(1, stats.completedTasks)
        assertEquals(50, stats.progressPercent)
    }
}
