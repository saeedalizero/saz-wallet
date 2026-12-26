package com.saz.wallet.update

import androidx.annotation.Keep
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.saz.wallet.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

/** A GitHub release newer than the installed build. */
data class AppUpdate(
    val version: String,
    val currentVersion: String,
    /** The release's APK when it has one, otherwise the release page. */
    val downloadUrl: String,
)

/**
 * Looks up the latest published GitHub release and decides whether to offer it. Drafts are
 * ignored; pre-releases are included so existing installs can move onto the 0.x preview channel
 * without reinstalling. A version the user chose to skip stays hidden until a newer one is published.
 */
class AppUpdateChecker @Inject constructor(
    private val httpClient: HttpClient,
    private val dataStore: DataStore<Preferences>,
) {

    @Keep
    @Serializable
    // GitHub omits these fields on some releases, so they need defaults to deserialize.
    @Suppress("DataClassDefaultValues")
    data class ReleaseDto(
        @SerialName("tag_name")
        val tagName: String,
        @SerialName("html_url")
        val htmlUrl: String,
        @SerialName("draft")
        val draft: Boolean = false,
        @SerialName("prerelease")
        val prerelease: Boolean = false,
        @SerialName("assets")
        val assets: List<AssetDto> = emptyList(),
        @SerialName("body")
        val body: String = "",
    )

    @Keep
    @Serializable
    data class AssetDto(
        @SerialName("name")
        val name: String,
        @SerialName("browser_download_url")
        val downloadUrl: String,
    )

    /** Returns the update to offer, or null when up to date, skipped, offline or on any error. */
    suspend fun findUpdate(currentVersionName: String = BuildConfig.VERSION_NAME): AppUpdate? {
        val release = fetchLatestRelease() ?: return null
        return pickUpdate(
            release = release,
            currentVersionName = currentVersionName,
            skippedVersion = skippedVersion(),
            currentVersionCode = BuildConfig.VERSION_CODE,
        )
    }

    // Runs on the app scope, which has no exception handler: a storage error must not crash.
    suspend fun skipVersion(version: String) {
        try {
            dataStore.edit { it[SkippedVersionKey] = version }
        } catch (e: IOException) {
            Timber.w(e, "Couldn't save the skipped update")
        }
    }

    private suspend fun skippedVersion(): String? = try {
        dataStore.data.first()[SkippedVersionKey]
    } catch (e: IOException) {
        Timber.w(e, "Couldn't read the skipped update")
        null
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun fetchLatestRelease(): ReleaseDto? = try {
        withContext(Dispatchers.IO) {
            withTimeoutOrNull(REQUEST_TIMEOUT_MS) {
                val response = httpClient.get(LATEST_RELEASE_URL) {
                    header(HttpHeaders.Accept, "application/vnd.github+json")
                    header(HttpHeaders.UserAgent, "SazWallet/${BuildConfig.VERSION_NAME}")
                }
                // 404 = no releases yet, 403 = rate limited. Either way there is nothing to offer.
                if (response.status.isSuccess()) {
                    response.body<List<ReleaseDto>>().firstOrNull { !it.draft }
                } else {
                    null
                }
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.w(e, "Update check failed")
        null
    }

    companion object {
        /** Decides whether [release] should be offered over [currentVersionName]. */
        internal fun pickUpdate(
            release: ReleaseDto,
            currentVersionName: String,
            skippedVersion: String?,
            currentVersionCode: Int? = null,
        ): AppUpdate? {
            if (release.draft) return null
            val current = AppVersion.parse(currentVersionName)
            val latest = AppVersion.parse(release.tagName)?.takeIf { latest ->
                val releaseCode = release.buildVersionCode()
                val isNewer = if (releaseCode != null && currentVersionCode != null) {
                    releaseCode > currentVersionCode
                } else {
                    current != null && latest > current
                }
                isNewer && latest != AppVersion.parse(skippedVersion)
            }
            val downloadUrl = release.downloadUrl()
            return if (current != null && latest != null && downloadUrl != null) {
                AppUpdate(
                    version = latest.toString(),
                    currentVersion = current.toString(),
                    downloadUrl = downloadUrl,
                )
            } else {
                null
            }
        }

        private fun ReleaseDto.buildVersionCode(): Int? =
            BUILD_CODE_REGEX.find(body)?.groupValues?.get(1)?.toIntOrNull()

        /** The release's APK when it has one, otherwise the release page; https only. */
        private fun ReleaseDto.downloadUrl(): String? {
            val apk = assets.firstOrNull { it.name == RELEASE_APK_NAME }
                ?: assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
            return apk?.downloadUrl?.takeIf { it.isHttps() } ?: htmlUrl.takeIf { it.isHttps() }
        }

        private fun String.isHttps(): Boolean = startsWith("https://")

        private const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/saeedalizero/saz-wallet/releases?per_page=10"
        private const val RELEASE_APK_NAME = "app-release.apk"
        private val BUILD_CODE_REGEX = Regex("""\bbuild\s+(\d+)\b""", RegexOption.IGNORE_CASE)
        private const val REQUEST_TIMEOUT_MS = 10_000L

        private val SkippedVersionKey = stringPreferencesKey("app_update_skipped_version")
    }
}
