package com.trcalled.linknotes.core.updates

/**
 * Pure semantic version comparator handling tags like "v1.0.0", "1.2.0", or "1.0.0-alpha".
 */
object VersionComparator {

    data class ParsedVersion(
        val major: Int,
        val minor: Int,
        val patch: Int,
        val isPreRelease: Boolean
    )

    fun parse(raw: String): ParsedVersion? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        if (cleaned.isEmpty()) return null
        val coreAndPre = cleaned.split("-", limit = 2)
        val nums = coreAndPre[0].split(".")
        if (nums.isEmpty()) return null
        val major = nums.getOrNull(0)?.toIntOrNull() ?: return null
        val minor = nums.getOrNull(1)?.toIntOrNull() ?: 0
        val patch = nums.getOrNull(2)?.toIntOrNull() ?: 0
        val isPre = coreAndPre.size > 1 && coreAndPre[1].isNotBlank()
        return ParsedVersion(major, minor, patch, isPre)
    }

    /** Returns true when [latestTag] is strictly newer than [currentVersion]. */
    fun isNewer(currentVersion: String, latestTag: String): Boolean {
        val cur = parse(currentVersion) ?: return false
        val lat = parse(latestTag) ?: return false
        return when {
            lat.major != cur.major -> lat.major > cur.major
            lat.minor != cur.minor -> lat.minor > cur.minor
            lat.patch != cur.patch -> lat.patch > cur.patch
            cur.isPreRelease && !lat.isPreRelease -> true
            else -> false
        }
    }
}
