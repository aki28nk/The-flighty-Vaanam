package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.GitHubSyncState
import com.example.data.model.GitHubSyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Checks public GitHub Releases for `aki28nk/Vaanam` with zero auth keys required.
 * Uses numeric semantic version comparison so newer builds (e.g. v1.0.1 > v1.0) are always detected.
 */
object GitHubReleaseService {
    const val REPO_SLUG = "aki28nk/Vaanam"
    private const val LATEST_RELEASE_URL = "https://api.github.com/repos/$REPO_SLUG/releases/latest"
    private const val RELEASES_LIST_URL = "https://api.github.com/repos/$REPO_SLUG/releases?per_page=1"
    const val HTML_RELEASES_URL = "https://github.com/$REPO_SLUG/releases"

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .build()

    private fun currentTimeStamp(): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        return fmt.format(Date())
    }

    internal fun isRemoteNewer(remoteTag: String, installedVersion: String): Boolean {
        val remoteParts = remoteTag
            .removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .split(".")
            .mapNotNull { it.toIntOrNull() }
        val localParts = installedVersion
            .removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .split(".")
            .mapNotNull { it.toIntOrNull() }

        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    private fun fetchJson(url: String, installed: String): Pair<Int, String> {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "VaanamGo-Android/$installed")
            .build()
        return client.newCall(req).execute().use { resp ->
            resp.code to resp.body?.string().orEmpty()
        }
    }

    suspend fun checkLatestRelease(): GitHubSyncStatus = withContext(Dispatchers.IO) {
        val installed = BuildConfig.VERSION_NAME
        val checkedAt = currentTimeStamp()
        try {
            // Try /releases/latest first, then fall back to /releases?per_page=1
            var latestObj: JSONObject? = null
            val (latestCode, latestBody) = fetchJson(LATEST_RELEASE_URL, installed)
            if (latestCode in 200..299 && latestBody.isNotBlank()) {
                latestObj = JSONObject(latestBody)
            } else {
                val (listCode, listBody) = fetchJson(RELEASES_LIST_URL, installed)
                if (listCode == 404) {
                    return@withContext GitHubSyncStatus(
                        state = GitHubSyncState.NO_RELEASES,
                        installedVersion = installed,
                        releaseUrl = HTML_RELEASES_URL,
                        lastCheckedLabel = "Checked $checkedAt",
                        releaseNotes = "Push to GitHub to publish your first APK release.",
                    )
                }
                if (listCode !in 200..299) {
                    return@withContext GitHubSyncStatus(
                        state = GitHubSyncState.OFFLINE,
                        installedVersion = installed,
                        releaseUrl = HTML_RELEASES_URL,
                        lastCheckedLabel = "Checked $checkedAt",
                        releaseNotes = "GitHub returned HTTP $listCode.",
                    )
                }
                val arr = JSONArray(listBody)
                if (arr.length() > 0) {
                    latestObj = arr.getJSONObject(0)
                }
            }

            if (latestObj == null) {
                return@withContext GitHubSyncStatus(
                    state = GitHubSyncState.NO_RELEASES,
                    installedVersion = installed,
                    releaseUrl = HTML_RELEASES_URL,
                    lastCheckedLabel = "Checked $checkedAt",
                    releaseNotes = "Push to main/tag to trigger GitHub Actions APK release.",
                )
            }

            val tag = latestObj.optString("tag_name", "v$installed")
            val htmlUrl = latestObj.optString("html_url", HTML_RELEASES_URL)
            val notes = latestObj.optString("body", "").take(160).trim()
            val updateAvailable = isRemoteNewer(tag, installed)

            GitHubSyncStatus(
                state = if (updateAvailable) GitHubSyncState.UPDATE_AVAILABLE else GitHubSyncState.SYNCED,
                installedVersion = installed,
                latestTag = tag,
                releaseNotes = notes.ifEmpty { "Latest build published from GitHub Actions." },
                releaseUrl = htmlUrl,
                lastCheckedLabel = "Synced $checkedAt",
            )
        } catch (_: Exception) {
            GitHubSyncStatus(
                state = GitHubSyncState.OFFLINE,
                installedVersion = installed,
                releaseUrl = HTML_RELEASES_URL,
                lastCheckedLabel = "Offline • $checkedAt",
                releaseNotes = "Could not reach github.com right now.",
            )
        }
    }
}
