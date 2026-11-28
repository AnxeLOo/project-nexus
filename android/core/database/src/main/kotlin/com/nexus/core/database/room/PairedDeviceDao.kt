package com.nexus.core.database.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO do Room com operações CRUD completas e acesso assíncrono via [Flow] e `suspend`.
 */
@Dao
interface PairedDeviceDao {

    @Query("SELECT * FROM paired_devices ORDER BY is_trusted DESC, last_seen_at_epoch_ms DESC")
    fun observeAll(): Flow<List<PairedDeviceEntity>>

    @Query("SELECT * FROM paired_devices WHERE id = :deviceId LIMIT 1")
    suspend fun getById(deviceId: String): PairedDeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PairedDeviceEntity)

    @Update
    suspend fun update(entity: PairedDeviceEntity)

    @Query("UPDATE paired_devices SET is_trusted = :isTrusted WHERE id = :deviceId")
    suspend fun updateTrustStatus(deviceId: String, isTrusted: Boolean)

    @Query("DELETE FROM paired_devices WHERE id = :deviceId")
    suspend fun deleteById(deviceId: String)

    @Query("SELECT COUNT(*) FROM paired_devices")
    suspend fun count(): Int
}
