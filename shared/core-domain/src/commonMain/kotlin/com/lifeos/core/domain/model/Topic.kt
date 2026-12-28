package com.lifeos.core.domain.model

import kotlinx.datetime.LocalDate

enum class BlockKind { TEXT, HEADING, CHECK, DONE, BULLET, QUOTE, CODE, DIVIDER }

data class TopicBlock(val id: String, val kind: BlockKind, val text: String) {
    init { require(id.isNotBlank()) }
}

/**
 * A subject/project that groups tasks. Progress is NEVER stored: it is computed from the topic's real tasks
 * (P4-1). [colorArgb]/[iconKey] are optional presentation hints persisted with the topic.
 */
data class Topic(
    val id: TopicId,
    val title: String,
    val startDate: LocalDate,
    val description: String = "",
    val tag: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val endDate: LocalDate? = null,
    val isArchived: Boolean = false,
    val colorArgb: Long? = null,
    val iconKey: String? = null,
    val parentId: TopicId? = null,
    val isFolder: Boolean = false,
    val blocks: List<TopicBlock> = emptyList(),
) {
    init {
        requireNotBlank(title, "Topic title")
        require(parentId != id)
        require(blocks.isEmpty() || description.isEmpty())
        require(blocks.distinctBy { it.id }.size == blocks.size)
        require(!isFolder || (blocks.isEmpty() && description.isEmpty() && endDate == null))
        require(endDate == null || endDate >= startDate) { "Topic endDate must not be before startDate" }
    }
}
