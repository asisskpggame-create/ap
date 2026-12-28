package com.lifeos.core.data

import androidx.room3.withWriteTransaction
import com.lifeos.core.data.repository.storageCall
import com.lifeos.core.domain.model.Task

/** A drop changes only task headers. A missing card rolls the entire move back. */
class BoardStore(private val db: AppDatabase) {
    suspend fun applyMove(changes: List<Task>) = storageCall {
        db.withWriteTransaction {
            val dao = db.taskDao()
            for (task in changes) {
                val affected = dao.moveCard(task.id.value, task.status.name, task.completedOn?.toString(),
                    requireNotNull(task.boardIndex))
                check(affected == 1)
            }
        }
    }
}
