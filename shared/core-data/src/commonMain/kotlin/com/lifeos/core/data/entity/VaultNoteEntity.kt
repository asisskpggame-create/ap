package com.lifeos.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Room row for a vault note (table `vault_notes`, schema v2). It holds ONLY encrypted strings
 * (`vault:v1:…` from the vault cipher, purposes `vault.title:<id>` / `vault.body:<id>`): plaintext never reaches the database.
 * There is deliberately no mapper to `VaultNote` here: encrypting/decrypting needs the cipher, which lives in
 * feature-vault (a later vault repository does the mapping).
 */
@Entity(tableName = "vault_notes")
@kotlinx.serialization.Serializable
data class VaultNoteEntity(
    @PrimaryKey val id: String,
    val encryptedTitle: String,
    val encryptedBody: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)
