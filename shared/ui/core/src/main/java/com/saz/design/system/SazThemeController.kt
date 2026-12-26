package com.saz.design.system

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.saz.design.system.colors.ColorShades
import com.saz.design.system.colors.SazColors

/**
 * Accent palettes the user can pick when *not* using system (Material You) dynamic color.
 * Each maps to one of the [SazColors] families and seeds the primary/secondary tonal roles.
 */
enum class SazAccent(val shades: ColorShades) {
    Purple(SazColors.Purple),
    Grey(SazColors.Grey),
    Blue(SazColors.Blue),
    Green(SazColors.Green),
    Orange(SazColors.Orange),
    Pink(SazColors.Pink),
    Red(SazColors.Red),
    Yellow(SazColors.Yellow),
}

/**
 * App-wide appearance preferences backing the Material 3 theme.
 *
 * Holds Compose [androidx.compose.runtime.MutableState] so that reading these inside
 * [SazMaterial3Theme] makes the whole app recompose/re-theme the instant the user changes them
 * in Settings. Values are persisted to [android.content.SharedPreferences]; call [ensureLoaded]
 * once at app start (see the Application class).
 */
object SazThemeController {
    private const val PREFS = "saz_theme_prefs"
    private const val KEY_DYNAMIC = "use_dynamic_color"
    private const val KEY_ACCENT = "accent"
    private const val KEY_COMPACT = "compact_ui"

    /** When true (and on Android 12+), the scheme is generated from the wallpaper (Material You). */
    var useDynamicColor by mutableStateOf(true)
        private set

    /** The accent used when [useDynamicColor] is false (or below Android 12). */
    var accent by mutableStateOf(SazAccent.Purple)
        private set

    /** When true, the whole UI is drawn smaller (spacing, components and text) to fit more. */
    var compactUi by mutableStateOf(false)
        private set

    @Volatile
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        useDynamicColor = prefs.getBoolean(KEY_DYNAMIC, true)
        accent = runCatching {
            SazAccent.valueOf(prefs.getString(KEY_ACCENT, SazAccent.Purple.name)!!)
        }.getOrDefault(SazAccent.Purple)
        compactUi = prefs.getBoolean(KEY_COMPACT, false)
        loaded = true
    }

    fun setUseDynamicColor(context: Context, value: Boolean) {
        useDynamicColor = value
        persist(context)
    }

    fun setAccent(context: Context, value: SazAccent) {
        accent = value
        persist(context)
    }

    fun setCompactUi(context: Context, value: Boolean) {
        compactUi = value
        persist(context)
    }

    private fun persist(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DYNAMIC, useDynamicColor)
            .putString(KEY_ACCENT, accent.name)
            .putBoolean(KEY_COMPACT, compactUi)
            .apply()
    }
}
