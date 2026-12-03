package com.papic.vault.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    // ─── Family Profiles ─────────────────────────────────────────────────────
    @Query(
        """
        SELECT p.id, p.name, p.relationshipLabel, p.isPrimary, p.requireReauth, p.sortOrder,
               (SELECT COUNT(*) FROM credentials c WHERE c.profile_id = p.id) AS credentialCount,
               (SELECT COUNT(*) FROM notes n WHERE n.profile_id = p.id) AS noteCount
        FROM family_profiles p
        ORDER BY p.isPrimary DESC, p.sortOrder ASC, p.createdAt ASC
        """
    )
    fun observeProfilesWithCounts(): Flow<List<ProfileWithCounts>>

    @Query("SELECT * FROM family_profiles ORDER BY isPrimary DESC, sortOrder ASC, createdAt ASC")
    suspend fun getAllProfiles(): List<FamilyProfileEntity>

    @Query("SELECT * FROM family_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: String): FamilyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: FamilyProfileEntity)

    @Query("DELETE FROM family_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)

    // ─── Personal Notes (Strictly isolated by profile_id) ────────────────────
    @Query(
        """
        SELECT * FROM notes
        WHERE profile_id = :profileId
        ORDER BY is_pinned DESC, updated_at DESC
        """
    )
    fun observeNotesForProfile(profileId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: String): NoteEntity?

    @Query("SELECT * FROM notes")
    suspend fun getAllNotes(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: String)

    // ─── Credentials (Strictly isolated by profile_id) ───────────────────────
    @Query(
        """
        SELECT * FROM credentials
        WHERE profile_id = :profileId
        ORDER BY is_pinned DESC, updated_at DESC
        """
    )
    fun observeCredentialsForProfile(profileId: String): Flow<List<CredentialEntity>>

    @Query("SELECT * FROM credentials WHERE id = :credentialId LIMIT 1")
    suspend fun getCredentialById(credentialId: String): CredentialEntity?

    @Query("SELECT * FROM credentials WHERE profile_id = :profileId")
    suspend fun getCredentialsForProfile(profileId: String): List<CredentialEntity>

    @Query("SELECT * FROM credentials")
    suspend fun getAllCredentials(): List<CredentialEntity>

    @Query("SELECT * FROM credential_fields WHERE credential_id = :credentialId ORDER BY sortOrder ASC")
    suspend fun getFieldsForCredential(credentialId: String): List<CredentialFieldEntity>

    @Query("SELECT * FROM credential_fields")
    suspend fun getAllCredentialFields(): List<CredentialFieldEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCredential(credential: CredentialEntity)

    @Query("UPDATE credentials SET is_favorite = :isFavorite, updated_at = :updatedAt WHERE id = :credentialId")
    suspend fun setCredentialFavorite(credentialId: String, isFavorite: Boolean, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFields(fields: List<CredentialFieldEntity>)

    @Query("DELETE FROM credential_fields WHERE credential_id = :credentialId")
    suspend fun deleteFieldsForCredential(credentialId: String)

    @Transaction
    suspend fun saveCredentialWithFields(
        credential: CredentialEntity,
        fields: List<CredentialFieldEntity>
    ) {
        upsertCredential(credential)
        deleteFieldsForCredential(credential.id)
        if (fields.isNotEmpty()) {
            insertFields(fields)
        }
    }

    @Query("DELETE FROM credentials WHERE id = :credentialId")
    suspend fun deleteCredential(credentialId: String)

    // ─── Attachments ─────────────────────────────────────────────────────────
    @Query("SELECT * FROM attachments WHERE owner_id = :ownerId ORDER BY createdAt DESC")
    fun observeAttachmentsForOwner(ownerId: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE profile_id = :profileId")
    suspend fun getAttachmentsForProfile(profileId: String): List<AttachmentEntity>

    @Query("SELECT * FROM attachments")
    suspend fun getAllAttachments(): List<AttachmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttachment(attachment: AttachmentEntity)

    @Query("DELETE FROM attachments WHERE id = :attachmentId")
    suspend fun deleteAttachment(attachmentId: String)

    @Query("DELETE FROM family_profiles")
    suspend fun clearAllProfilesCascade()

    // ─── Activity Logs (Offline Audit Trail) ─────────────────────────────────
    @Query("SELECT * FROM activity_logs ORDER BY timestamp_epoch_ms DESC LIMIT 300")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAllActivityLogs()
}
