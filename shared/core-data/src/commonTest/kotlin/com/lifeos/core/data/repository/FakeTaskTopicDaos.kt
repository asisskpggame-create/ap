package com.lifeos.core.data.repository

import com.lifeos.core.data.dao.TaskDao
import com.lifeos.core.data.dao.TopicDao
import com.lifeos.core.data.entity.SubtaskEntity
import com.lifeos.core.data.entity.TaskEntity
import com.lifeos.core.data.entity.TopicEntity

/** In-memory task + subtask tables. Mimics the primary keys, the foreign key and the cascade delete. */
class FakeTaskDao(var failWith: Exception? = null) : TaskDao {
    val taskRows = linkedMapOf<String, TaskEntity>()
    val subtaskRows = linkedMapOf<String, SubtaskEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(task: TaskEntity) {
        check()
        require(task.id !in taskRows) { "constraint" }
        taskRows[task.id] = task
    }
    override suspend fun update(task: TaskEntity) { check(); taskRows[task.id] = task }
    override suspend fun moveCard(id: String, status: String, completedOn: String?, position: Int): Int {
        check()
        val task = taskRows[id] ?: return 0
        taskRows[id] = task.copy(status = status, completedOn = completedOn, boardIndex = position)
        return 1
    }
    override suspend fun getAll(): List<TaskEntity> { check(); return taskRows.values.sortedBy { it.title } }
    override suspend fun getById(id: String): TaskEntity? { check(); return taskRows[id] }
    override suspend fun delete(id: String) {
        check()
        taskRows.remove(id)
        subtaskRows.values.removeAll { it.taskId == id }
    }

    override suspend fun insertSubtasks(subtasks: List<SubtaskEntity>) {
        check()
        subtasks.forEach {
            require(it.taskId in taskRows) { "foreign key" }
            require(it.id !in subtaskRows) { "constraint" }
        }
        subtasks.forEach { subtaskRows[it.id] = it }
    }
    override suspend fun getSubtasksOf(taskId: String): List<SubtaskEntity> {
        check()
        return subtaskRows.values.filter { it.taskId == taskId }.sortedBy { it.sortIndex }
    }
    override suspend fun getAllSubtasks(): List<SubtaskEntity> {
        check()
        return subtaskRows.values.sortedWith(compareBy({ it.taskId }, { it.sortIndex }))
    }
    override suspend fun deleteSubtasksOf(taskId: String) {
        check()
        subtaskRows.values.removeAll { it.taskId == taskId }
    }
}

class FakeTopicDao(var failWith: Exception? = null) : TopicDao {
    val rows = linkedMapOf<String, TopicEntity>()
    private fun check() { failWith?.let { throw it } }

    override suspend fun insert(topic: TopicEntity) {
        check()
        require(topic.id !in rows) { "constraint" }
        rows[topic.id] = topic
    }
    override suspend fun update(topic: TopicEntity) { check(); rows[topic.id] = topic }
    override suspend fun getAll(): List<TopicEntity> { check(); return rows.values.sortedBy { it.title } }
    override suspend fun getById(id: String): TopicEntity? { check(); return rows[id] }
    override suspend fun archive(id: String) { check(); rows[id]?.let { rows[id] = it.copy(isArchived = true) } }
}
