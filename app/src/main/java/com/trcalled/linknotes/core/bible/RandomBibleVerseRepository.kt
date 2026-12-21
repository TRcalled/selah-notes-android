package com.trcalled.linknotes.core.bible

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * Offline-first live fetcher and local cache for random public-domain BSB verses
 * from https://bible.helloao.org/api/BSB/{BOOK}/{CHAPTER}.simple.json.
 *
 * Never blocks cold start; cached verses stay available completely offline alongside
 * the bundled 100+ verse [BsbOfflineVerseBank].
 */
class RandomBibleVerseRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun loadCachedVerses(): List<RandomBibleVerse> {
        val raw = prefs.getString(KEY_CACHED_VERSES, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<RandomBibleVerse>>(raw)
        }.getOrDefault(emptyList())
    }

    fun saveCachedVerses(verses: List<RandomBibleVerse>) {
        val trimmed = verses
            .distinctBy { "${it.translation}:${it.bookId}:${it.chapter}:${it.verse}" }
            .take(MAX_CACHED_VERSES)
        runCatching {
            prefs.edit()
                .putString(KEY_CACHED_VERSES, json.encodeToString(trimmed))
                .apply()
        }
    }

    fun lastShownVerseId(): String? = prefs.getString(KEY_LAST_SHOWN_ID, null)

    fun recordLastShownVerseId(id: String) {
        prefs.edit().putString(KEY_LAST_SHOWN_ID, id).apply()
    }

    fun isOnline(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Fetches a genuine random verse from any of the 66 books & 1,189 chapters in BSB,
     * caches it locally, and returns it (or null if offline/unreachable).
     */
    suspend fun fetchLiveRandomVerse(): RandomBibleVerse? = withContext(Dispatchers.IO) {
        if (!isOnline()) return@withContext null

        val existing = loadCachedVerses()
        val lastId = lastShownVerseId()

        repeat(2) {
            val (book, chapter) = RandomBibleVerseEngine.pickRandomChapter()
            val url = RandomBibleVerseEngine.buildChapterUrl(book.id, chapter)
            val raw = runCatching { httpGet(url) }.getOrNull() ?: return@repeat
            val parsed = RandomBibleVerseEngine.parseChapterJson(raw)
            val chosen = RandomBibleVerseEngine.pickCompactVerse(
                parsed.filterNot { "bsb_${it.bookId}_${it.chapter}_${it.verse}" == lastId }
                    .ifEmpty { parsed }
            )
            if (chosen != null) {
                saveCachedVerses(listOf(chosen) + existing)
                return@withContext chosen
            }
        }
        null
    }

    private fun httpGet(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "LinkNotesAndroid/1.1")
        }
        try {
            if (connection.responseCode !in 200..299) {
                error("HTTP ${connection.responseCode}")
            }
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val PREFS_NAME = "link_notes_random_verses"
        const val KEY_CACHED_VERSES = "cached_bsb_verses_json"
        const val KEY_LAST_SHOWN_ID = "last_shown_verse_id"
        const val MAX_CACHED_VERSES = 80
        const val TIMEOUT_MS = 5_000
    }
}
