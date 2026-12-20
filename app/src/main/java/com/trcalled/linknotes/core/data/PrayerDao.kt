package com.trcalled.linknotes.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayers ORDER BY createdAtEpochMs DESC")
    fun observeAllPrayers(): Flow<List<PrayerEntity>>

    @Query("SELECT * FROM prayers ORDER BY createdAtEpochMs DESC")
    suspend fun getAllPrayersOnce(): List<PrayerEntity>

    @Query("SELECT * FROM prayers WHERE status = :status ORDER BY COALESCE(answeredAtEpochMs, createdAtEpochMs) DESC")
    fun observeByStatus(status: PrayerStatus): Flow<List<PrayerEntity>>

    @Query("SELECT * FROM prayers WHERE isTestimony = 1 OR (status = 'ANSWERED' AND testimonyNote != '') ORDER BY COALESCE(answeredAtEpochMs, createdAtEpochMs) DESC")
    fun observeTestimonies(): Flow<List<PrayerEntity>>

    @Query("SELECT * FROM prayers WHERE id = :prayerId LIMIT 1")
    suspend fun getById(prayerId: Long): PrayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(prayer: PrayerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(prayers: List<PrayerEntity>)

    @Query(
        "UPDATE prayers SET status = :status, answeredAtEpochMs = :answeredAt, " +
            "testimonyNote = :testimonyNote, isTestimony = :isTestimony WHERE id = :prayerId"
    )
    suspend fun updateAnswerState(
        prayerId: Long,
        status: PrayerStatus,
        answeredAt: Long?,
        testimonyNote: String,
        isTestimony: Boolean
    )

    @Query("DELETE FROM prayers WHERE id = :prayerId")
    suspend fun deleteById(prayerId: Long)

    @Query("DELETE FROM prayers")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM prayers")
    suspend fun count(): Int
}
