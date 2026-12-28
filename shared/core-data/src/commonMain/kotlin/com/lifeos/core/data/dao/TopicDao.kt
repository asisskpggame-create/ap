package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.TopicEntity

/**
 * Topics table access (all `suspend`, ADR-005). Topics are archived, not deleted: what happens to tasks that point
 * at a deleted topic is an open decision, so no delete function exists yet.
 */
@Dao
interface TopicDao {
    @Insert
    suspend fun insert(topic: TopicEntity)

    @Update
    suspend fun update(topic: TopicEntity)

    @Query("SELECT * FROM topics ORDER BY title")
    suspend fun getAll(): List<TopicEntity>

    @Query("SELECT * FROM topics WHERE id = :id")
    suspend fun getById(id: String): TopicEntity?

    @Query("UPDATE topics SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: String)
}
