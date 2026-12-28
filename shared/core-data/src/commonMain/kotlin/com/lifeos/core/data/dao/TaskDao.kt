package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.SubtaskEntity
import com.lifeos.core.data.entity.TaskEntity

/**
 * Tasks and their subtasks (all `suspend`, ADR-005). Deleting a task removes its subtasks through the foreign key.
 * To change a task's subtasks: [deleteSubtasksOf] then [insertSubtasks] (the repository does both in one transaction).
 */
@Dao
interface TaskDao {
    @Insert
    suspend fun insert(task: TaskEntity)

    @Update
    suspend fun update(task: TaskEntity)

    @Query("UPDATE tasks SET status = :status, completedOn = :completedOn, boardIndex = :position WHERE id = :id")
    suspend fun moveCard(id: String, status: String, completedOn: String?, position: Int): Int

    @Query("SELECT * FROM tasks ORDER BY title")
    suspend fun getAll(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: String): TaskEntity?

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String)

    @Insert
    suspend fun insertSubtasks(subtasks: List<SubtaskEntity>)

    @Query("SELECT * FROM task_subtasks WHERE taskId = :taskId ORDER BY sortIndex")
    suspend fun getSubtasksOf(taskId: String): List<SubtaskEntity>

    @Query("SELECT * FROM task_subtasks ORDER BY taskId, sortIndex")
    suspend fun getAllSubtasks(): List<SubtaskEntity>

    @Query("DELETE FROM task_subtasks WHERE taskId = :taskId")
    suspend fun deleteSubtasksOf(taskId: String)
}
