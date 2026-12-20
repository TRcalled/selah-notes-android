package com.trcalled.linknotes.core.data

import android.content.Context
import android.content.SharedPreferences
import com.trcalled.linknotes.core.theme.AccentPreset
import com.trcalled.linknotes.core.theme.AppFontChoice
import com.trcalled.linknotes.core.theme.BlbTranslation
import com.trcalled.linknotes.core.theme.ReadingMode
import com.trcalled.linknotes.core.theme.RevealSpeed
import com.trcalled.linknotes.core.theme.SurfaceLook
import com.trcalled.linknotes.core.theme.TidinessStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * Lightweight, synchronous-first offline preference store backed by SharedPreferences
 * so cold launch renders immediately with the user's reading mode, accent, and Surface Look.
 */
class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(load())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    private fun load(): AppPreferences {
        return AppPreferences(
            readingMode = enumOrDefault(prefs.getString(KEY_READING_MODE, null), ReadingMode.FOLLOW_SYSTEM),
            preDimMode = enumOrDefault(prefs.getString(KEY_PRE_DIM_MODE, null), ReadingMode.FOLLOW_SYSTEM),
            surfaceLook = enumOrDefault(prefs.getString(KEY_SURFACE_LOOK, null), SurfaceLook.LIQUID_GLASS),
            accentPreset = enumOrDefault(prefs.getString(KEY_ACCENT_PRESET, null), AccentPreset.WARM_SOFT_BLUE),
            customHue = prefs.getFloat(KEY_CUSTOM_HUE, 211f),
            noteFont = enumOrDefault(prefs.getString(KEY_NOTE_FONT, null), AppFontChoice.SANS),
            scriptureFont = enumOrDefault(prefs.getString(KEY_SCRIPTURE_FONT, null), AppFontChoice.EDITORIAL_SERIF),
            gentleRevealEnabled = prefs.getBoolean(KEY_GENTLE_REVEAL, true),
            revealSpeed = enumOrDefault(prefs.getString(KEY_REVEAL_SPEED, null), RevealSpeed.GENTLE),
            reduceMotionOverride = prefs.getBoolean(KEY_REDUCE_MOTION, false),
            tidinessStyle = enumOrDefault(prefs.getString(KEY_TIDINESS_STYLE, null), TidinessStyle.SERMON_OUTLINE),
            showMetadataByDefault = prefs.getBoolean(KEY_SHOW_METADATA, true),
            autoFormatLive = prefs.getBoolean(KEY_AUTO_FORMAT_LIVE, true),
            autoNormalizeRefs = prefs.getBoolean(KEY_AUTO_NORMALIZE_REFS, true),
            autoCallouts = prefs.getBoolean(KEY_AUTO_CALLOUTS, true),
            preferredBlbTranslation = enumOrDefault(prefs.getString(KEY_BLB_TRANSLATION, null), BlbTranslation.ESV),
            devotionStreakCount = prefs.getInt(KEY_STREAK_COUNT, 0),
            lastDevotionDateIso = prefs.getString(KEY_LAST_DEVOTION_DATE, "") ?: ""
        )
    }

    fun update(transform: (AppPreferences) -> AppPreferences) {
        _preferences.update { current ->
            val next = transform(current)
            persist(next)
            next
        }
    }

    fun toggleDimSanctuary() {
        update { current ->
            if (current.readingMode == ReadingMode.AMOLED) {
                current.copy(readingMode = current.preDimMode.takeIf { it != ReadingMode.AMOLED } ?: ReadingMode.FOLLOW_SYSTEM)
            } else {
                current.copy(
                    preDimMode = current.readingMode,
                    readingMode = ReadingMode.AMOLED
                )
            }
        }
    }

    fun applyTidinessPreset(style: TidinessStyle) {
        update { current ->
            current.copy(
                tidinessStyle = style,
                showMetadataByDefault = style.showMetadataByDefault,
                autoFormatLive = style.autoFormatLive,
                autoNormalizeRefs = style.autoNormalizeRefs,
                autoCallouts = style.autoCallouts
            )
        }
    }

    fun recordDevotionCompletion(today: LocalDate = LocalDate.now()) {
        update { current ->
            val todayIso = today.toString()
            if (current.lastDevotionDateIso == todayIso) {
                return@update current
            }
            val yesterdayIso = today.minusDays(1).toString()
            val newStreak = if (current.lastDevotionDateIso == yesterdayIso) {
                current.devotionStreakCount + 1
            } else {
                1
            }
            current.copy(
                devotionStreakCount = newStreak,
                lastDevotionDateIso = todayIso
            )
        }
    }

    /** Returns effective streak (0 if user missed yesterday). */
    fun activeStreak(prefs: AppPreferences = _preferences.value, today: LocalDate = LocalDate.now()): Int {
        if (prefs.devotionStreakCount <= 0 || prefs.lastDevotionDateIso.isBlank()) return 0
        val todayIso = today.toString()
        val yesterdayIso = today.minusDays(1).toString()
        return if (prefs.lastDevotionDateIso == todayIso || prefs.lastDevotionDateIso == yesterdayIso) {
            prefs.devotionStreakCount
        } else {
            0
        }
    }

    private fun persist(p: AppPreferences) {
        prefs.edit()
            .putString(KEY_READING_MODE, p.readingMode.name)
            .putString(KEY_PRE_DIM_MODE, p.preDimMode.name)
            .putString(KEY_SURFACE_LOOK, p.surfaceLook.name)
            .putString(KEY_ACCENT_PRESET, p.accentPreset.name)
            .putFloat(KEY_CUSTOM_HUE, p.customHue)
            .putString(KEY_NOTE_FONT, p.noteFont.name)
            .putString(KEY_SCRIPTURE_FONT, p.scriptureFont.name)
            .putBoolean(KEY_GENTLE_REVEAL, p.gentleRevealEnabled)
            .putString(KEY_REVEAL_SPEED, p.revealSpeed.name)
            .putBoolean(KEY_REDUCE_MOTION, p.reduceMotionOverride)
            .putString(KEY_TIDINESS_STYLE, p.tidinessStyle.name)
            .putBoolean(KEY_SHOW_METADATA, p.showMetadataByDefault)
            .putBoolean(KEY_AUTO_FORMAT_LIVE, p.autoFormatLive)
            .putBoolean(KEY_AUTO_NORMALIZE_REFS, p.autoNormalizeRefs)
            .putBoolean(KEY_AUTO_CALLOUTS, p.autoCallouts)
            .putString(KEY_BLB_TRANSLATION, p.preferredBlbTranslation.name)
            .putInt(KEY_STREAK_COUNT, p.devotionStreakCount)
            .putString(KEY_LAST_DEVOTION_DATE, p.lastDevotionDateIso)
            .apply()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }

    private companion object {
        const val PREFS_NAME = "link_notes_preferences"
        const val KEY_READING_MODE = "reading_mode"
        const val KEY_PRE_DIM_MODE = "pre_dim_mode"
        const val KEY_SURFACE_LOOK = "surface_look"
        const val KEY_ACCENT_PRESET = "accent_preset"
        const val KEY_CUSTOM_HUE = "custom_hue"
        const val KEY_NOTE_FONT = "note_font"
        const val KEY_SCRIPTURE_FONT = "scripture_font"
        const val KEY_GENTLE_REVEAL = "gentle_reveal"
        const val KEY_REVEAL_SPEED = "reveal_speed"
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_TIDINESS_STYLE = "tidiness_style"
        const val KEY_SHOW_METADATA = "show_metadata"
        const val KEY_AUTO_FORMAT_LIVE = "auto_format_live"
        const val KEY_AUTO_NORMALIZE_REFS = "auto_normalize_refs"
        const val KEY_AUTO_CALLOUTS = "auto_callouts"
        const val KEY_BLB_TRANSLATION = "blb_translation"
        const val KEY_STREAK_COUNT = "devotion_streak_count"
        const val KEY_LAST_DEVOTION_DATE = "last_devotion_date"
    }
}
