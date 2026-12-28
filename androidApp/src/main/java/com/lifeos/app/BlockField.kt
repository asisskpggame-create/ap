package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.domain.model.BlockKind
import com.lifeos.core.domain.model.TopicBlock
import java.util.UUID

private fun BlockKind.labelId() = when (this) {
    BlockKind.TEXT -> R.string.block_text
    BlockKind.HEADING -> R.string.block_heading
    BlockKind.BULLET -> R.string.block_bullet
    BlockKind.CHECK, BlockKind.DONE -> R.string.block_check
    BlockKind.QUOTE -> R.string.block_quote
    BlockKind.CODE -> R.string.block_code
    BlockKind.DIVIDER -> R.string.block_divider
}

@Composable
internal fun BlockMenu(open: Boolean, dismiss: () -> Unit, allowDivider: Boolean = true, select: (BlockKind) -> Unit) {
    DropdownMenu(open, dismiss) {
        BlockKind.entries.filter { it != BlockKind.DONE && (allowDivider || it != BlockKind.DIVIDER) }.forEach { kind ->
            DropdownMenuItem(text = { Text(stringResource(kind.labelId())) }, onClick = { dismiss(); select(kind) })
        }
    }
}

@Composable
internal fun BlockField(block: TopicBlock, index: Int, draft: TopicSession, drag: WorkspaceDrag, enabled: Boolean) {
    var kinds by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    fun change(value: TopicBlock) = draft.edit { update(value) }
    fun insert(next: TopicBlock) = draft.edit { insert(listOf(next), block.id) }
    Surface(drag.row(block.id).fillMaxWidth().alpha(if (drag.moving == block.id) .45f else 1f),
        color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                drag.Handle(block.id)
                Box {
                    TextButton(onClick = { kinds = true }, enabled = enabled) { Text(stringResource(block.kind.labelId()) + " ▾") }
                    BlockMenu(kinds, { kinds = false }, block.text.isEmpty()) { change(block.copy(kind = it)) }
                }
                Spacer(Modifier.weight(1f))
                Box {
                    TextButton(onClick = { menu = true }, enabled = enabled) { Text(stringResource(R.string.block_actions)) }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.insert_below)) }, onClick = {
                            menu = false
                            insert(TopicBlock(UUID.randomUUID().toString(), BlockKind.TEXT, ""))
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.duplicate_block)) }, onClick = {
                            menu = false
                            insert(block.copy(id = UUID.randomUUID().toString()))
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.move_up)) }, enabled = index > 0, onClick = {
                            menu = false
                            draft.edit { move(block.id, index - 1) }
                        })
                        DropdownMenuItem(text = { Text(stringResource(R.string.move_down)) },
                            enabled = index < draft.blocks.lastIndex, onClick = {
                                menu = false
                                draft.edit { move(block.id, index + 1) }
                            })
                        DropdownMenuItem(text = { Text(stringResource(R.string.delete_block), color = MaterialTheme.colorScheme.error) },
                            onClick = { menu = false; draft.edit { remove(block.id) } })
                    }
                }
            }
            if (block.kind == BlockKind.DIVIDER) HorizontalDivider(Modifier.padding(8.dp))
            else Row(verticalAlignment = Alignment.CenterVertically) {
                if (block.kind == BlockKind.CHECK || block.kind == BlockKind.DONE) {
                    Checkbox(block.kind == BlockKind.DONE, {
                        change(block.copy(kind = if (it) BlockKind.DONE else BlockKind.CHECK))
                    }, enabled = enabled)
                }
                if (block.kind == BlockKind.BULLET) Text("• ", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(block.text, { change(block.copy(text = it)) }, Modifier.weight(1f), enabled = enabled,
                    placeholder = { Text(stringResource(block.kind.labelId())) }, maxLines = 12,
                    textStyle = blockStyle(block.kind))
            }
        }
    }
}

@Composable
private fun blockStyle(kind: BlockKind) = when (kind) {
    BlockKind.HEADING -> MaterialTheme.typography.titleLarge
    BlockKind.QUOTE -> MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic)
    BlockKind.CODE -> MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, textDirection = TextDirection.Ltr)
    else -> MaterialTheme.typography.bodyLarge
}

@Composable
internal fun NoteContent(block: TopicBlock, modifier: Modifier) {
    when (block.kind) {
        BlockKind.DIVIDER -> HorizontalDivider(modifier.padding(vertical = 10.dp))
        BlockKind.QUOTE, BlockKind.CODE -> {
            Text(block.text, modifier.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
                .padding(12.dp), style = blockStyle(block.kind))
        }
        else -> Text((if (block.kind == BlockKind.BULLET) "• " else "") + block.text, modifier,
            style = blockStyle(block.kind), textDecoration = if (block.kind == BlockKind.DONE)
                androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
    }
}
