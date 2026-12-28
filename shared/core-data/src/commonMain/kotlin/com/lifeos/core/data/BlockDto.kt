package com.lifeos.core.data

import com.lifeos.core.domain.model.BlockKind
import com.lifeos.core.domain.model.TopicBlock
import kotlinx.serialization.Serializable

@Serializable
internal data class BlockDto(val id: String, val kind: String, val text: String) {
    fun block() = TopicBlock(id, BlockKind.valueOf(kind), text)
}

internal fun TopicBlock.toBlockDto() = BlockDto(id, kind.name, text)
