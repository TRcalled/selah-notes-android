package com.trcalled.linknotes

import android.app.Application
import com.trcalled.linknotes.core.data.LinkNotesDatabase

class LinkNotesApp : Application() {
    val database: LinkNotesDatabase by lazy {
        LinkNotesDatabase.getInstance(this)
    }
}
