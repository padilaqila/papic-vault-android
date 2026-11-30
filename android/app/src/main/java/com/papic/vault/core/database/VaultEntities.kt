package com.papic.vault.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "family_profiles",
    indices = [Index(value = ["name"], unique = true)]
)
data class FamilyProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relationshipLabel: String = "Pribadi",
    val isPrimary: Boolean = false,
    val requireReauth: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = FamilyProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profile_id", "is_pinned", "updated_at"])]
)
data class NoteEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    val title: String,
    val category: String = "Umum",
    val tagsCsv: String = "",
    val bodyPlain: String? = null,
    val encBody: ByteArray? = null,
    val isConfidential: Boolean = false,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "is_pinned") val isPinned: Boolean = false,
    val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "credentials",
    foreignKeys = [
        ForeignKey(
            entity = FamilyProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profile_id", "category_type", "is_pinned", "updated_at"])]
)
data class CredentialEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "category_type") val categoryType: String,
    val customCategoryName: String = "",
    val title: String,
    val subtitlePreview: String = "",
    val tagsCsv: String = "",
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "is_pinned") val isPinned: Boolean = false,
    val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(
    tableName = "credential_fields",
    foreignKeys = [
        ForeignKey(
            entity = CredentialEntity::class,
            parentColumns = ["id"],
            childColumns = ["credential_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["credential_id"])]
)
data class CredentialFieldEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "credential_id") val credentialId: String,
    val fieldKey: String,
    val fieldLabel: String,
    val fieldType: String,
    val sensitivityTier: String,
    val plainValue: String? = null,
    val encValue: ByteArray? = null,
    val maskedHint: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "attachments",
    foreignKeys = [
        ForeignKey(
            entity = FamilyProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["owner_id"]), Index(value = ["profile_id"])]
)
data class AttachmentEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "profile_id") val profileId: String,
    @ColumnInfo(name = "owner_type") val ownerType: String, // "CREDENTIAL" | "NOTE"
    @ColumnInfo(name = "owner_id") val ownerId: String,
    val displayName: String,
    val mimeType: String,
    val byteSize: Long,
    val sha256Plaintext: String,
    val createdAt: Long
)

data class ProfileWithCounts(
    val id: String,
    val name: String,
    val relationshipLabel: String,
    val isPrimary: Boolean,
    val requireReauth: Boolean,
    val sortOrder: Int,
    val credentialCount: Int,
    val noteCount: Int
)

@Entity(
    tableName = "activity_logs",
    indices = [Index(value = ["timestamp_epoch_ms"])]
)
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val actionType: String, // LOGIN_PIN, LOGIN_BIO, VIEW_CREDENTIAL, VIEW_NOTE, COPY, CREATE, UPDATE, DELETE, BACKUP, RESTORE
    val title: String,
    val detail: String = "",
    @ColumnInfo(name = "timestamp_epoch_ms") val timestampEpochMs: Long
)
