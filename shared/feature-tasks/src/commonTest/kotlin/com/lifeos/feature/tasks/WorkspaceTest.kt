package com.lifeos.feature.tasks

import com.lifeos.core.domain.model.*
import kotlinx.datetime.LocalDate
import kotlin.test.*

class WorkspaceTest {
    private val day = LocalDate(2026, 12, 27)
    private val page = Topic(TopicId("p"), "جزوه", day)
    private val folder = Topic(TopicId("a"), "کتاب", day, isFolder = true)
    private val child = Topic(TopicId("b"), "فصل", day, parentId = folder.id, isFolder = true)
    private val leaf = Topic(TopicId("c"), "بخش", day, parentId = child.id, isFolder = true)
    private val card = Task(TaskId("a"), "تمرین", TaskCategory.STUDY, TaskPriority.HIGH,
        topicId = page.id, subtasks = listOf(Subtask(SubtaskId("s"), "اول")))

    @Test fun folderMovesRejectCyclesAndDuplicateSiblings() {
        val tree = TopicTree(listOf(folder, child, leaf, page))
        assertFalse(tree.canPlace(folder.id, folder.id))
        assertFalse(tree.canPlace(folder.id, leaf.id))
        assertFalse(tree.canPlace(page.id, TopicId("missing")))
        assertFalse(tree.canPlace(child.id, page.id))
        assertFalse(tree.valid(folder.copy(isArchived = true)))
        assertFalse(tree.valid(leaf.copy(parentId = null, title = "كتاب")))
        assertTrue(tree.valid(leaf.copy(parentId = null)))
        assertEquals(listOf(folder, child, leaf), tree.path(leaf.id))
        assertEquals(listOf(folder.id), tree.destinations(child.id).map { it.id })
        assertTrue(tree.destinations(folder.id).isEmpty())
        assertEquals(listOf(page.id), topicOptions(listOf(folder, child, page), null).map { it.id })
    }

    @Test fun invalidImportedPathsTerminateAndCanBeRepaired() {
        val tree = TopicTree(listOf(folder.copy(parentId = child.id), child))
        assertEquals(2, tree.path(child.id).size)
        assertFalse(tree.canPlace(page.id, child.id))
        assertTrue(tree.canPlace(child.id, null))
    }

    @Test fun legacyLineBreaksAndLiteralMarkdownSurvive() {
        val old = page.copy(description = "# عنوان\n\n- [x] انجام\n- [ ] کار\n> نقل\n")
        val blocks = old.document()
        assertEquals(6, blocks.size)
        assertEquals(BlockKind.HEADING, blocks[0].kind)
        assertEquals(BlockKind.DONE, blocks[2].kind)
        assertEquals(BlockKind.TEXT, blocks[4].kind)
        assertEquals("", blocks.last().text)
        val fresh = page.copy(blocks = blocks + TopicBlock("literal", BlockKind.TEXT, "# سطر\n- [ ] واقعی"))
        assertEquals(fresh.blocks, fresh.document())
        assertTrue(fresh.matches("واقعي"))
        assertEquals(BlockKind.DONE, fresh.toggleLine(blocks[3]).blocks[3].kind)
        assertFailsWith<IllegalArgumentException> { fresh.copy(blocks = blocks + blocks.first()) }
    }

    @Test fun blockMoveAndUndoOperateOnIdentityNotText() {
        val a = TopicBlock("a", BlockKind.TEXT, "متن")
        val b = a.copy(id = "b")
        val history = BlockHistory(listOf(a, b))
        history.move("a", 1)
        assertEquals(listOf(b, a), history.items)
        history.update(a.copy(text = "الف"))
        history.update(a.copy(text = "الف ب"))
        history.undo()
        assertEquals(listOf(b, a), history.items)
        history.undo()
        assertEquals(listOf(a, b), history.items)
        history.redo()
        history.remove("a")
        assertFalse(history.canRedo)
        history.undo()
        history.insert(listOf(a.copy(id = "c")), "b")
        assertEquals(listOf("b", "c", "a"), history.items.map { it.id })
        assertFailsWith<IllegalArgumentException> { history.insert(listOf(b)) }
    }

    @Test fun templatesAppendWithoutReplacingExistingContent() {
        var id = 0
        val initial = page.copy(description = "محتوای من").document()
        val history = BlockHistory(initial)
        TopicTemplate.entries.forEach { template ->
            val additions = template.create { (++id).toString() }
            history.insert(additions)
            assertTrue(additions.any { it.kind == BlockKind.CHECK })
            assertEquals(initial.first(), history.items.first())
        }
        repeat(TopicTemplate.entries.size) { history.undo() }
        assertEquals(initial, history.items)
    }

    @Test fun boardChangesStatusWithoutLosingLinksOrSubtasks() {
        val done = boardMove(listOf(card), card.id, TaskStatus.COMPLETED, null, day).single()
        assertEquals(day, done.completedOn)
        assertEquals(card.subtasks, done.subtasks)
        assertEquals(card.topicId, done.topicId)
        val reopened = boardMove(listOf(done), card.id, TaskStatus.IN_PROGRESS, null, day).single()
        assertNull(reopened.completedOn)
        assertEquals(TaskStatus.IN_PROGRESS, reopened.status)
        assertEquals(0, buildTopicPage(page, listOf(reopened), day).stats.percent)
        assertEquals(100, buildTopicPage(page, listOf(done), day).stats.percent)
    }

    @Test fun reorderIsStableWithMissingIndicesAndDuplicateTitles() {
        val b = card.copy(id = TaskId("b"))
        val c = card.copy(id = TaskId("c"))
        val tasks = listOf(c, b, card)
        val changes = boardMove(tasks, c.id, TaskStatus.TODO, b.id, day).associateBy { it.id }
        val result = tasks.map { changes[it.id] ?: it }
        assertEquals(listOf(card.id, c.id, b.id), result.boardColumns().getValue(TaskStatus.TODO).map { it.id })
        assertTrue(boardMove(result, c.id, TaskStatus.TODO, b.id, day).isEmpty())
        assertTrue(boardMove(tasks, b.id, TaskStatus.CANCELLED, c.id, day).isEmpty())
    }
}
