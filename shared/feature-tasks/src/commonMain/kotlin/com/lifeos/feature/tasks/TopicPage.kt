package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Task
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.topic.TopicDashboardStats
import com.lifeos.core.domain.topic.topicDashboardStats
import kotlinx.datetime.LocalDate

/**
 * P4-1f. Everything the topic page shows. [stats] come ONLY from `topicDashboardStats` (real tasks, cancelled ones
 * ignored, `percent == null` = "no data", never 0%). [tasks] is the same topic's task list in `buildTaskList` order
 * and DOES include cancelled tasks (the user can still see them; they just do not count toward progress).
 */
data class TopicPageState(val topic: Topic, val stats: TopicDashboardStats, val tasks: List<TaskListItem>)

fun buildTopicPage(topic: Topic, allTasks: List<Task>, today: LocalDate): TopicPageState =
    TopicPageState(
        topic = topic,
        stats = topicDashboardStats(topic.id, allTasks, today),
        tasks = buildTaskList(allTasks, TaskFilter(topicId = topic.id), today),
    )
