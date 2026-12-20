package com.trcalled.linknotes.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class LinkTypeConverters {
    @TypeConverter
    fun fromNoteMode(mode: NoteMode): String = mode.name

    @TypeConverter
    fun toNoteMode(value: String): NoteMode =
        NoteMode.entries.firstOrNull { it.name == value } ?: NoteMode.SERMON

    @TypeConverter
    fun fromPrayerStatus(status: PrayerStatus): String = status.name

    @TypeConverter
    fun toPrayerStatus(value: String): PrayerStatus =
        PrayerStatus.entries.firstOrNull { it.name == value } ?: PrayerStatus.PRAYING
}

@Database(
    entities = [NoteEntity::class, PrayerEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(LinkTypeConverters::class)
abstract class LinkNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun prayerDao(): PrayerDao

    companion object {
        @Volatile
        private var instance: LinkNotesDatabase? = null

        fun getInstance(context: Context): LinkNotesDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LinkNotesDatabase::class.java,
                    "link_notes.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
