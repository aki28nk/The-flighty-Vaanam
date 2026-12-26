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
 * Reports honest real-time sync state to the phone app and links safely to the release page.
 */
object GitHubReleaseService {
    const val REPO_SLUG = "aki28nk/Vaanam"
    private const val RELEASES_URL = "https://api.github.com/repos/$REPO_SLUG/releases?per_page=1"
    const val HTML_RELEASES_URL = "https://github.com/$REPO_SLUG/releases"

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private fun currentTimeStamp(): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        return fmt.format(Date())
    }

    suspend fun checkLatestRelease(): GitHubSyncStatus = withContext(Dispatchers.IO) {
        val installed = BuildConfig.VERSION_NAME
        val checkedAt = currentTimeStamp()
        try {
            val req = Request.Builder()
                .url(RELEASES_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "VaanamGo-Android/$installed")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext GitHubSyncStatus(
                        state = if (resp.code == 404) GitHubSyncState.NO_RELEASES else GitHubSyncState.OFFLINE,
                        installedVersion = installed,
                        releaseUrl = HTML_RELEASES_URL,
                        lastCheckedLabel = "Checked $checkedAt",
                        releaseNotes = if (resp.code == 404) "Repo not found or no releases published yet." else "HTTP ${resp.code} from GitHub",
                    )
                }
                val body = resp.body?.string().orEmpty()
                val arr = JSONArray(body)
                if (arr.length() == 0) {
                    return@withContext GitHubSyncStatus(
                        state = GitHubSyncState.NO_RELEASES,
                        installedVersion = installed,
                        releaseUrl = HTML_RELEASES_URL,
                        lastCheckedLabel = "Checked $checkedAt",
                        releaseNotes = "Push to main/tag to trigger GitHub Actions APK release.",
                    )
                }
                val latest: JSONObject = arr.getJSONObject(0)
                val tag = latest.optString("tag_name", "v1.0")
                val htmlUrl = latest.optString("html_url", HTML_RELEASES_URL)
                val notes = latest.optString("body", "").take(140).trim()
                val normalizedTag = tag.removePrefix("v").removePrefix("V")
                val normalizedInstalled = installed.removePrefix("v").removePrefix("V")

                val state = if (normalizedTag == normalizedInstalled || normalizedTag.startsWith("$normalizedInstalled.0")) {
                    GitHubSyncState.SYNCED
                } else {
                    GitHubSyncState.UPDATE_AVAILABLE
                }

                GitHubSyncStatus(
                    state = state,
                    installedVersion = installed,
                    latestTag = tag,
                    releaseNotes = notes.ifEmpty { "Latest build published from GitHub Actions." },
                    releaseUrl = htmlUrl,
                    lastCheckedLabel = "Synced $checkedAt",
                )
            }
        } catch (e: Exception) {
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
