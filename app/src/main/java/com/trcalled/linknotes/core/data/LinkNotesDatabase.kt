package com.trcalled.linknotes.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class NoteConverters {
    @TypeConverter
    fun fromNoteMode(mode: NoteMode): String = mode.name

    @TypeConverter
    fun toNoteMode(value: String): NoteMode =
        NoteMode.entries.firstOrNull { it.name == value } ?: NoteMode.SERMON
}

@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(NoteConverters::class)
abstract class LinkNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var instance: LinkNotesDatabase? = null

        fun getInstance(context: Context): LinkNotesDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LinkNotesDatabase::class.java,
                    "link_notes.db"
                ).build().also { instance = it }
            }
        }
    }
}
