package com.trcalled.linknotes.core.updates

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.trcalled.linknotes.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
private data class GitHubReleaseAsset(
    val name: String = "",
    @SerialName("browser_download_url")
    val downloadUrl: String = ""
)

@Serializable
private data class GitHubReleaseResponse(
    @SerialName("tag_name")
    val tagName: String = "",
    val body: String = "",
    @SerialName("html_url")
    val htmlUrl: String = "",
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val assets: List<GitHubReleaseAsset> = emptyList()
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val version: String,
        val notes: String,
        val releaseUrl: String,
        val apkUrl: String
    ) : UpdateCheckResult()

    data object UpToDate : UpdateCheckResult()
    data object SkippedNotWifi : UpdateCheckResult()
    data object SkippedRecent : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Opt-in, Wi-Fi-only daily release checker for TRcalled/selah-notes-android.
 * Never runs unless enabled and never blocks offline use.
 */
object GitHubUpdateChecker {

    private const val RELEASES_API_URL =
        "https://api.github.com/repos/TRcalled/selah-notes-android/releases/latest"
    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
    private const val TIMEOUT_MS = 6_000

    private val json = Json { ignoreUnknownKeys = true }

    fun isOnWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    suspend fun checkForUpdates(
        context: Context,
        lastCheckEpochMs: Long,
        forceManual: Boolean = false
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        if (!forceManual) {
            if (System.currentTimeMillis() - lastCheckEpochMs < ONE_DAY_MS) {
                return@withContext UpdateCheckResult.SkippedRecent
            }
            if (!isOnWifi(context)) {
                return@withContext UpdateCheckResult.SkippedNotWifi
            }
        }

        runCatching {
            val connection = (URL(RELEASES_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LinkNotes/${BuildConfig.VERSION_NAME}")
            }

            try {
                val code = connection.responseCode
                if (code == 404) {
                    return@withContext UpdateCheckResult.UpToDate
                }
                if (code !in 200..299) {
                    return@withContext UpdateCheckResult.Error("Couldn't reach GitHub right now (HTTP $code).")
                }
                val raw = connection.inputStream.bufferedReader().use { it.readText() }
                val release = json.decodeFromString<GitHubReleaseResponse>(raw)
                if (release.draft || release.tagName.isBlank()) {
                    return@withContext UpdateCheckResult.UpToDate
                }
                val latestVersion = release.tagName.trim()
                if (VersionComparator.isNewer(BuildConfig.VERSION_NAME, latestVersion)) {
                    val apkAsset = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                    val safeReleaseUrl = if (release.htmlUrl.startsWith("https://github.com/")) {
                        release.htmlUrl
                    } else {
                        "https://github.com/TRcalled/selah-notes-android/releases"
                    }
                    val safeApkUrl = apkAsset?.downloadUrl
                        ?.takeIf { it.startsWith("https://github.com/") }
                        ?: safeReleaseUrl

                    UpdateCheckResult.UpdateAvailable(
                        version = latestVersion,
                        notes = release.body.trim().take(800),
                        releaseUrl = safeReleaseUrl,
                        apkUrl = safeApkUrl
                    )
                } else {
                    UpdateCheckResult.UpToDate
                }
            } finally {
                connection.disconnect()
            }
        }.getOrElse {
            UpdateCheckResult.Error("No connection right now. Try again when you're online.")
        }
    }
}
