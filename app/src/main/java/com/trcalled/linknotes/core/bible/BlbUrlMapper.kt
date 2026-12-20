package com.trcalled.linknotes.core.bible

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.trcalled.linknotes.core.theme.BlbTranslation

/**
 * Maps detected English or Tagalog Bible references to exact Blue Letter Bible URLs
 * using BLB's canonical 3-letter book codes and the user's preferred translation.
 */
object BlbUrlMapper {

    fun buildUrl(
        verse: DetectedVerse,
        translation: BlbTranslation
    ): String {
        val versePart = verse.verseStart ?: 1
        return "https://www.blueletterbible.org/${translation.code}/${verse.book.blbCode}/${verse.chapter}/$versePart/"
    }

    fun buildUrl(
        reference: String,
        translation: BlbTranslation
    ): String? {
        val detected = VerseDetector.detectFirst(reference) ?: return null
        return buildUrl(detected, translation)
    }

    fun buildSearchUrl(
        query: String,
        translation: BlbTranslation
    ): String {
        val encoded = query.trim().replace(Regex("\\s+"), "+")
        return "https://www.blueletterbible.org/search/search.cfm?Criteria=$encoded&t=${translation.code.uppercase()}"
    }

    fun openInBlb(
        context: Context,
        verse: DetectedVerse,
        translation: BlbTranslation
    ): Boolean {
        val url = buildUrl(verse, translation)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
