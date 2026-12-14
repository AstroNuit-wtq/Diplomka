package ru.berdsk.transport

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import java.time.LocalDate
import java.time.ZoneId

class AppSettings(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var themeId: AppThemeId
        get() {
            val raw = prefs.getString(KEY_THEME, AppThemeId.SYSTEM.name) ?: AppThemeId.SYSTEM.name
            // Map removed NEON to SYSTEM for users who had it selected.
            if (raw == "NEON") return AppThemeId.SYSTEM
            return runCatching { AppThemeId.valueOf(raw) }.getOrDefault(AppThemeId.SYSTEM)
        }
        set(value) {
            prefs.edit().putString(KEY_THEME, value.name).apply()
        }

    var favorites: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        set(value) {
            // SharedPreferences returns a live mutable set on some Android versions.
            // Always write a defensive copy.
            prefs.edit().putStringSet(KEY_FAVORITES, value.toSet()).apply()
        }

    fun toggleFavorite(routeKey: String): Boolean {
        val next = favorites.toMutableSet()
        val added = if (routeKey in next) {
            next.remove(routeKey)
            false
        } else {
            next.add(routeKey)
            true
        }
        favorites = next
        return added
    }

    fun isFavorite(routeKey: String): Boolean = routeKey in favorites

    /** When false, the «Недавно открывали» section is hidden. */
    var showRecent: Boolean
        get() = prefs.getBoolean(KEY_SHOW_RECENT, true)
        set(value) {
            prefs.edit().putBoolean(KEY_SHOW_RECENT, value).apply()
        }

    /** JSON is used because route keys themselves contain the old '|' separator. */
    var recentRoutes: List<String>
        get() {
            maybeClearRecentAtMidnight()
            val raw = prefs.getString(KEY_RECENT, "[]") ?: "[]"
            return runCatching {
                val array = JSONArray(raw)
                (0 until array.length())
                    .mapNotNull { index -> array.optString(index).takeIf(String::isNotBlank) }
            }.getOrDefault(emptyList())
        }
        set(value) {
            val array = JSONArray()
            value.asSequence().filter(String::isNotBlank).distinct().take(MAX_RECENT).forEach(array::put)
            prefs.edit().putString(KEY_RECENT, array.toString()).apply()
        }

    fun pushRecent(routeKey: String) {
        if (!showRecent) return
        recentRoutes = buildList {
            add(routeKey)
            addAll(recentRoutes.filterNot { it == routeKey })
        }
    }

    /**
     * Clears the recent list once per local calendar day at/after 00:00.
     * Called lazily on read so no background alarm is required.
     */
    private fun maybeClearRecentAtMidnight() {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone).toString()
        val last = prefs.getString(KEY_RECENT_DAY, "") ?: ""
        if (last != today) {
            prefs.edit()
                .putString(KEY_RECENT, "[]")
                .putString(KEY_RECENT_DAY, today)
                .apply()
        }
    }

    companion object {
        private const val PREFS = "transport-settings"
        private const val KEY_THEME = "theme_id"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_RECENT = "recent_routes"
        private const val KEY_RECENT_DAY = "recent_day"
        private const val KEY_SHOW_RECENT = "show_recent"
        private const val MAX_RECENT = 8
    }
}

internal fun TransportRoute.routeKey(): String = number + "|" + kind.name + "|" + endpoints
