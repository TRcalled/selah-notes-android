package com.trcalled.linknotes.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAtEpochMs DESC")
    fun observeAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    fun observeNoteById(noteId: Long): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE isPinnedToReflect = 1 ORDER BY updatedAtEpochMs DESC")
    fun observePinnedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE mode = :mode ORDER BY updatedAtEpochMs DESC")
    fun observeNotesByMode(mode: NoteMode): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Query("UPDATE notes SET isPinnedToReflect = :pinned, updatedAtEpochMs = :updatedAt WHERE id = :noteId")
    suspend fun setPinnedToReflect(noteId: Long, pinned: Boolean, updatedAt: Long)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteById(noteId: Long)

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int
}
