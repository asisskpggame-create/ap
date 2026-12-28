package com.lifeos.feature.tasks

import com.lifeos.core.common.PersianDigits
import com.lifeos.core.domain.model.BlockKind
import com.lifeos.core.domain.model.Topic
import com.lifeos.core.domain.model.TopicBlock

fun String.searchKey(): String = PersianDigits.normalize(this).trim().lowercase()
    .replace('ي', 'ی').replace('ك', 'ک').replace('\u200C', ' ')

fun Topic.matches(query: String): Boolean {
    val key = query.searchKey()
    return key.isEmpty() || title.searchKey().contains(key) || description.searchKey().contains(key) ||
        tag?.searchKey()?.contains(key) == true || blocks.any { key in it.text.searchKey() }
}

typealias NoteKind = BlockKind

private val legacyPrefixes = mapOf("# " to BlockKind.HEADING, "- [ ] " to BlockKind.CHECK, "- [x] " to BlockKind.DONE)

/** Convert old notes in memory. Opening a topic does not write to the database. */
fun Topic.document(): List<TopicBlock> {
    if (blocks.isNotEmpty() || description.isEmpty()) return blocks
    return description.lines().mapIndexed { index, raw ->
        val prefix = legacyPrefixes.keys.firstOrNull { raw.startsWith(it) }
        TopicBlock("legacy-$index", legacyPrefixes[prefix] ?: BlockKind.TEXT, raw.removePrefix(prefix.orEmpty()))
    }
}

fun Topic.noteLines() = document().filter { it.kind == BlockKind.DIVIDER || it.text.isNotBlank() ||
    it.kind == BlockKind.CHECK || it.kind == BlockKind.DONE }

fun Topic.toggleLine(line: TopicBlock): Topic {
    val kind = when (line.kind) {
        BlockKind.CHECK -> BlockKind.DONE
        BlockKind.DONE -> BlockKind.CHECK
        else -> return this
    }
    val current = document()
    val index = current.indexOf(line)
    if (index < 0) return this
    if (blocks.isEmpty()) {
        val raw = description.lines().toMutableList()
        raw[index] = (if (kind == BlockKind.DONE) "- [x] " else "- [ ] ") + line.text
        return copy(description = raw.joinToString("\n"))
    }
    return copy(blocks = current.toMutableList().apply { this[index] = line.copy(kind = kind) })
}

/** One history entry per continuous edit of a block, plus structural edits. */
class BlockHistory(initial: List<TopicBlock>) {
    var items = initial
        private set
    private val past = ArrayDeque<List<TopicBlock>>()
    private val future = ArrayDeque<List<TopicBlock>>()
    private var typing: String? = null
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()

    private fun commit(next: List<TopicBlock>, editing: String? = null) {
        if (next == items) return
        if (editing == null || editing != typing) {
            if (past.size == 50) past.removeFirst()
            past.addLast(items)
        }
        typing = editing
        future.clear()
        items = next
    }

    fun undo() {
        if (!canUndo) return
        future.addLast(items)
        items = past.removeLast()
        typing = null
    }

    fun redo() {
        if (!canRedo) return
        past.addLast(items)
        items = future.removeLast()
        typing = null
    }

    fun insert(blocks: List<TopicBlock>, after: String? = null) {
        val at = if (after == null) items.size else items.indexOfFirst { it.id == after } + 1
        val next = items.toMutableList().apply { addAll(at, blocks) }
        require(next.distinctBy { it.id }.size == next.size)
        commit(next)
    }

    fun update(block: TopicBlock) {
        val index = items.indexOfFirst { it.id == block.id }
        if (index < 0) return
        val editing = if (items[index].kind == block.kind) block.id else null
        commit(items.toMutableList().apply { this[index] = block }, editing)
    }

    fun remove(id: String) = commit(items.filterNot { it.id == id })

    fun move(id: String, destination: Int) {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0 || destination !in items.indices) return
        val next = items.toMutableList()
        next.add(destination, next.removeAt(index))
        commit(next)
    }
}
