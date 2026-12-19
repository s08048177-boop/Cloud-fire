package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

@Immutable
data class CloudPortal(
    val id: String,
    val name: String,
    val url: String,
    val description: String,
    val isFreeFireCloud: Boolean = false,
    val isGoogleDirect: Boolean = false,
    val isCustom: Boolean = false,
)

@Immutable
data class AppPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val cacheCapMb: Int = 32,
    val autoClearOnExit: Boolean = true,
    val desktopModeDefault: Boolean = false,
    val landscapeDefault: Boolean = true,
)

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPreferences(): AppPreferences = AppPreferences(
        language = AppLanguage.ENGLISH,
        cacheCapMb = prefs.getInt(KEY_CACHE_CAP_MB, 32).coerceIn(16, 128),
        autoClearOnExit = prefs.getBoolean(KEY_AUTO_CLEAR_EXIT, true),
        desktopModeDefault = prefs.getBoolean(KEY_DESKTOP_DEFAULT, false),
        landscapeDefault = prefs.getBoolean(KEY_LANDSCAPE_DEFAULT, true),
    )

    fun saveCacheCapMb(capMb: Int) {
        prefs.edit().putInt(KEY_CACHE_CAP_MB, capMb).apply()
    }

    fun saveAutoClearOnExit(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CLEAR_EXIT, enabled).apply()
    }

    fun saveDesktopModeDefault(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DESKTOP_DEFAULT, enabled).apply()
    }

    fun saveLandscapeDefault(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LANDSCAPE_DEFAULT, enabled).apply()
    }

    fun loadCustomPortals(): List<CloudPortal> {
        val raw = prefs.getString(KEY_CUSTOM_PORTALS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val url = obj.optString("url")
                    if (isValidHttpsUrl(url)) {
                        add(
                            CloudPortal(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                name = obj.optString("name", url),
                                url = url,
                                description = obj.optString("description", url),
                                isCustom = true,
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun addCustomPortal(name: String, url: String): List<CloudPortal> {
        val normalizedUrl = url.trim()
        require(isValidHttpsUrl(normalizedUrl)) { "Only valid https:// URLs are allowed." }
        val existing = loadCustomPortals().toMutableList()
        existing.add(
            0,
            CloudPortal(
                id = UUID.randomUUID().toString(),
                name = name.trim().ifEmpty { normalizedUrl },
                url = normalizedUrl,
                description = normalizedUrl,
                isCustom = true,
            ),
        )
        persistCustomPortals(existing)
        return existing
    }

    fun removeCustomPortal(id: String): List<CloudPortal> {
        val updated = loadCustomPortals().filterNot { it.id == id }
        persistCustomPortals(updated)
        return updated
    }

    private fun persistCustomPortals(portals: List<CloudPortal>) {
        val array = JSONArray()
        portals.forEach { portal ->
            array.put(
                JSONObject().apply {
                    put("id", portal.id)
                    put("name", portal.name)
                    put("url", portal.url)
                    put("description", portal.description)
                },
            )
        }
        prefs.edit().putString(KEY_CUSTOM_PORTALS, array.toString()).apply()
    }

    companion object {
        const val GOOGLE_HOME_URL = "https://www.google.com"
        const val GOOGLE_FF_CLOUD_SEARCH_URL = "https://www.google.com/search?q=play+free+fire+cloud+gaming"
        const val OFFICIAL_FF_PACKAGE = "com.dts.freefireth"
        const val OFFICIAL_FF_MAX_PACKAGE = "com.dts.freefiremax"
        const val PLAY_STORE_FF_URL = "https://play.google.com/store/apps/details?id=com.dts.freefireth"
        const val PLAY_STORE_FF_MAX_URL = "https://play.google.com/store/apps/details?id=com.dts.freefiremax"

        private const val PREFS_NAME = "cloudfire_prefs"
        private const val KEY_CACHE_CAP_MB = "cache_cap_mb"
        private const val KEY_AUTO_CLEAR_EXIT = "auto_clear_exit"
        private const val KEY_DESKTOP_DEFAULT = "desktop_default"
        private const val KEY_LANDSCAPE_DEFAULT = "landscape_default"
        private const val KEY_CUSTOM_PORTALS = "custom_portals"

        fun isValidHttpsUrl(raw: String): Boolean {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("https://", ignoreCase = true)) return false
            val afterScheme = trimmed.substringAfter("://")
            return afterScheme.isNotBlank() && afterScheme.contains(".") && !afterScheme.contains(" ")
        }

        fun googleDirectPortals(strings: AppStrings): List<CloudPortal> = listOf(
            CloudPortal(
                id = "google_home",
                name = "Google Search",
                url = GOOGLE_HOME_URL,
                description = strings.portalDescGoogle,
                isGoogleDirect = true,
            ),
            CloudPortal(
                id = "google_ff_search",
                name = "Free Fire Cloud Search",
                url = GOOGLE_FF_CLOUD_SEARCH_URL,
                description = strings.portalDescGoogleFfSearch,
                isGoogleDirect = true,
            ),
        )

        fun freeFireCloudPortals(strings: AppStrings): List<CloudPortal> = listOf(
            CloudPortal(
                id = "easyfun",
                name = "EasyFun.gg",
                url = "https://www.easyfun.gg",
                description = strings.portalDescEasyFun,
                isFreeFireCloud = true,
            ),
            CloudPortal(
                id = "cloudmoon",
                name = "CloudMoon",
                url = "https://cloudmoonapp.com",
                description = strings.portalDescCloudMoon,
                isFreeFireCloud = true,
            ),
            CloudPortal(
                id = "nowgg",
                name = "now.gg Cloud",
                url = "https://now.gg",
                description = strings.portalDescNowgg,
                isFreeFireCloud = true,
            ),
        )

        fun otherCloudPortals(strings: AppStrings): List<CloudPortal> = listOf(
            CloudPortal(
                id = "crazygames",
                name = "CrazyGames",
                url = "https://www.crazygames.com",
                description = strings.portalDescCrazy,
            ),
            CloudPortal(
                id = "poki",
                name = "Poki Instant",
                url = "https://poki.com",
                description = strings.portalDescPoki,
            ),
            CloudPortal(
                id = "geforce",
                name = "NVIDIA GeForce NOW",
                url = "https://play.geforcenow.com",
                description = strings.portalDescGeforce,
            ),
            CloudPortal(
                id = "xbox",
                name = "Xbox Cloud Gaming",
                url = "https://www.xbox.com/play",
                description = strings.portalDescXbox,
            ),
        )
    }
}
