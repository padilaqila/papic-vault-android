package com.papic.vault.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.papic.vault.core.crypto.VaultCryptoEngine
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        FamilyProfileEntity::class,
        NoteEntity::class,
        CredentialEntity::class,
        CredentialFieldEntity::class,
        AttachmentEntity::class,
        ActivityLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PapicVaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        const val DB_NAME = "papic_vault_encrypted.db"

        init {
            System.loadLibrary("sqlcipher")
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `activity_logs` (
                        `id` TEXT NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `detail` TEXT NOT NULL,
                        `timestamp_epoch_ms` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_activity_logs_timestamp_epoch_ms` ON `activity_logs` (`timestamp_epoch_ms`)"
                )
            }
        }

        fun openEncrypted(context: Context, dek: ByteArray): PapicVaultDatabase {
            val dbKey = VaultCryptoEngine.deriveSubkey(dek, "PAPIC-SQLCIPHER-DB-V1")
            val factory = SupportOpenHelperFactory(dbKey)
            return Room.databaseBuilder(
                context.applicationContext,
                PapicVaultDatabase::class.java,
                DB_NAME
            )
                .openHelperFactory(factory)
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
        }

        fun deleteDatabaseFiles(context: Context) {
            context.deleteDatabase(DB_NAME)
        }
    }
}
