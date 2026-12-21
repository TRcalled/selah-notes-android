package com.trcalled.linknotes

import android.app.Application
import com.trcalled.linknotes.core.bible.RandomBibleVerseRepository
import com.trcalled.linknotes.core.data.LinkNotesDatabase
import com.trcalled.linknotes.core.data.LinkNotesRepository
import com.trcalled.linknotes.core.data.PreferencesRepository

class LinkNotesApp : Application() {
    val database: LinkNotesDatabase by lazy {
        LinkNotesDatabase.getInstance(this)
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(this)
    }

    val randomVerseRepository: RandomBibleVerseRepository by lazy {
        RandomBibleVerseRepository(this)
    }

    val repository: LinkNotesRepository by lazy {
        LinkNotesRepository(
            noteDao = database.noteDao(),
            prayerDao = database.prayerDao(),
            preferences = preferencesRepository
        )
    }
}
