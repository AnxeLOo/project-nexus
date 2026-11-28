package com.nexus.core.database.room

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Banco de dados local SQLite gerenciado pela Room Persistence Library.
 */
@Database(
    entities = [PairedDeviceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {
    abstract fun pairedDeviceDao(): PairedDeviceDao

    companion object {
        const val DATABASE_NAME = "nexus_local.db"
    }
}
