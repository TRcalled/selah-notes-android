package com.trcalled.linknotes.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 4,
    exportSchema = true
)
@TypeConverters(LinkTypeConverters::class)
abstract class LinkNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun prayerDao(): PrayerDao

    companion object {
        /**
         * Non-destructive migration preserving all existing user notes from v1.0.0 / v1.1.0.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE notes ADD COLUMN richContentJson TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var instance: LinkNotesDatabase? = null

        fun getInstance(context: Context): LinkNotesDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LinkNotesDatabase::class.java,
                    "link_notes.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
