package com.lifeos.core.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.lifeos.core.data.BlockDto
import com.lifeos.core.data.toBlockDto
import com.lifeos.core.domain.model.TaskPriority
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json

/** Room row for [Topic] (table `topics`). Progress is never stored (derived from tasks, P4-1). Dates are ISO. */
@Entity(tableName = "topics")
@kotlinx.serialization.Serializable
data class TopicEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startDate: String,
    val description: String,
    val tag: String?,
    val priority: String,
    val endDate: String?,
    val isArchived: Boolean,
    val colorArgb: Long?,
    val iconKey: String?,
    val parentId: String? = null,
    @ColumnInfo(defaultValue = "0") val isFolder: Boolean = false,
    val blocksJson: String? = null,
)

fun Topic.toEntity(): TopicEntity = TopicEntity(
    id = id.value,
    title = title,
    startDate = startDate.toString(),
    description = description,
    tag = tag,
    priority = priority.name,
    endDate = endDate?.toString(),
    isArchived = isArchived,
    colorArgb = colorArgb,
    iconKey = iconKey,
    parentId = parentId?.value,
    isFolder = isFolder,
    blocksJson = blocks.takeIf { it.isNotEmpty() }?.let { Json.encodeToString(it.map { b -> b.toBlockDto() }) },
)

/** Throws [IllegalArgumentException] for a corrupt row (bad date/priority, endDate before startDate, blank title). */
fun TopicEntity.toDomain(): Topic = Topic(
    id = TopicId(id),
    title = title,
    startDate = LocalDate.parse(startDate),
    description = description,
    tag = tag,
    priority = TaskPriority.valueOf(priority),
    endDate = endDate?.let { LocalDate.parse(it) },
    isArchived = isArchived,
    colorArgb = colorArgb,
    iconKey = iconKey,
    parentId = parentId?.let(::TopicId),
    isFolder = isFolder,
    blocks = blocksJson?.let { Json.decodeFromString<List<BlockDto>>(it).map(BlockDto::block) }.orEmpty(),
)
