package com.lifeos.core.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.lifeos.core.data.entity.VaultNoteEntity

/** Encrypted vault rows (all `suspend`, ADR-005). The newest edited note comes first. */
@Dao
interface VaultNoteDao {
    @Insert
    suspend fun insert(note: VaultNoteEntity)

    @Update
    suspend fun update(note: VaultNoteEntity)

    @Query("SELECT * FROM vault_notes ORDER BY updatedAtEpochMillis DESC, id")
    suspend fun getAll(): List<VaultNoteEntity>

    @Query("SELECT * FROM vault_notes WHERE id = :id")
    suspend fun getById(id: String): VaultNoteEntity?

    @Query("DELETE FROM vault_notes WHERE id = :id")
    suspend fun delete(id: String)
}
