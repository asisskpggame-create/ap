package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicId

class TopicTree(topics: List<Topic>) {
    private val byId = topics.associateBy { it.id }
    private val children = topics.groupBy { it.parentId }

    fun folder(id: TopicId?) = byId[id]?.takeIf { it.isFolder && !it.isArchived }
    fun count(id: TopicId) = children[id].orEmpty().size

    fun path(id: TopicId?): List<Topic> {
        val result = mutableListOf<Topic>()
        val seen = mutableSetOf<TopicId>()
        var node = folder(id)
        while (node != null && seen.add(node.id)) {
            result.add(node)
            node = folder(node.parentId)
        }
        return result.asReversed()
    }

    fun canPlace(id: TopicId, parent: TopicId?): Boolean {
        var cursor = parent
        val seen = mutableSetOf(id)
        while (cursor != null) {
            if (!seen.add(cursor)) return false
            val node = folder(cursor) ?: return false
            cursor = node.parentId
        }
        return true
    }

    fun valid(topic: Topic): Boolean {
        if (!canPlace(topic.id, topic.parentId)) return false
        if (!topic.isFolder) return true
        if (topic.isArchived) return count(topic.id) == 0
        return children[topic.parentId].orEmpty().none {
            it.id != topic.id && it.isFolder && !it.isArchived && it.title.searchKey() == topic.title.searchKey()
        }
    }

    fun destinations(id: TopicId) = byId.values.filter { it.isFolder && !it.isArchived && canPlace(id, it.id) }
        .map { PickerOption(it.id, path(it.id).joinToString(" / ") { folder -> folder.title }) }
        .sortedBy { it.label }
}
