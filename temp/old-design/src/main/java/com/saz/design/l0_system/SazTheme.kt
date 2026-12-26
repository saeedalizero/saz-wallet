package com.saz.design.l0_system

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.core.view.WindowCompat
import com.saz.base.legacy.Theme
import com.saz.design.system.SazMaterial3Theme

@Deprecated("Old design system. Use `:saz-design` and Material3")
val LocalSazColors = compositionLocalOf<SazColors> { error("No SazColors") }

@Deprecated("Old design system. Use `:saz-design` and Material3")
val LocalSazTypography = compositionLocalOf<SazTypography> { error("No SazTypography") }

@Deprecated("Old design system. Use `:saz-design` and Material3")
val LocalSazShapes = compositionLocalOf<SazShapes> { error("No SazShapes") }

@Deprecated("Old design system. Use `:saz-design` and Material3")
object UI {
    val colors: SazColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSazColors.current

    val typo: SazTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalSazTypography.current

    val shapes: SazShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalSazShapes.current
}

/**
 * Legacy entry point, now **bridged onto Material 3 Expressive**.
 *
 * Instead of serving the old hardcoded palette, the deprecated `UI.colors` is now *derived from*
 * the active (and possibly dynamic / Material You) [MaterialTheme.colorScheme]. This means every
 * screen still written against the legacy `UI.*` design system automatically inherits the new
 * dynamic tonal theming with no per-file changes.
 */
@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazTheme(
    theme: Theme,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val dark = when (theme) {
        Theme.LIGHT -> false
        Theme.DARK, Theme.AMOLED_DARK -> true
        Theme.AUTO -> isDarkTheme
    }

    SazMaterial3Theme(
        dark = dark,
        isTrueBlack = theme == Theme.AMOLED_DARK,
    ) {
        // MaterialTheme.colorScheme here is the dynamic / tonal Expressive scheme.
        val scheme = MaterialTheme.colorScheme
        val colors = remember(scheme) { scheme.toSazColors() }
        // Type and shape tokens are derived from the M3 theme too, so legacy screens share one
        // type scale and one corner-radius scale with the Material 3 screens.
        val m3Typography = MaterialTheme.typography
        val m3Shapes = MaterialTheme.shapes
        val typography = remember(m3Typography) { m3Typography.toSazTypography() }
        val shapes = remember(m3Shapes) { m3Shapes.toSazShapes() }

        CompositionLocalProvider(
            LocalSazColors provides colors,
            LocalSazTypography provides typography,
            LocalSazShapes provides shapes
        ) {
            val view = LocalView.current
            if (!view.isInEditMode && view.context is Activity) {
                SideEffect {
                    val window = (view.context as Activity).window
                    window.statusBarColor = Color.Transparent.toArgb()
                    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                        colors.isLight
                }
            }

            content()
        }
    }
}

/**
 * Maps the Material 3 [ColorScheme] onto the legacy [SazColors] surface so old screens render
 * with the dynamic tonal theme. Financial semantics follow the same mapping used app-wide:
 * income/green -> tertiary, expense/red -> error, primary -> primary.
 */
private fun ColorScheme.toSazColors(): SazColors = object : SazColors {
    override val pure = surface
    override val pureInverse = onSurface

    override val gray = outline
    override val medium = surfaceVariant
    override val mediumInverse = inverseSurface

    override val primary = this@toSazColors.primary
    override val primary1 = inversePrimary

    // Income tonal palette.
    override val green = tertiary
    override val green1 = tertiaryContainer

    override val orange = secondary
    override val orange1 = secondaryContainer

    // Expense tonal palette.
    override val red = error
    override val red1 = errorContainer
    override val red1Inverse = onErrorContainer

    override val isLight = surface.luminance() > 0.5f
}

/**
 * Maps the legacy ten-style type scale onto the Material 3 scale. The `n*` ("number") variants
 * get tabular figures so amounts stay column-aligned. Callers that pass `.style(...)` still
 * override weight and colour; size, line height and letter spacing now come from M3.
 */
private fun Typography.toSazTypography(): SazTypography = object : SazTypography {
    override val h1 = displaySmallEmphasized
    override val h2 = headlineLargeEmphasized
    override val b1 = titleLargeEmphasized
    override val b2 = bodyLarge
    override val c = labelMedium

    override val nH1 = displaySmallEmphasized.tabular()
    override val nH2 = headlineLargeEmphasized.tabular()
    override val nB1 = titleLargeEmphasized.tabular()
    override val nB2 = bodyLarge.tabular()
    override val nC = labelMedium.tabular()
}

private fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = TabularFigures)

private const val TabularFigures = "tnum"

/**
 * Maps the legacy r1..r4 radii onto the Material 3 shape scale. r4 (the legacy card radius) maps
 * to `medium` rather than `small`, so legacy cards stay close to the M3 cards until they migrate.
 */
private fun Shapes.toSazShapes(): SazShapes = object : SazShapes() {
    override val r1 = extraLarge
    override val r1Top = extraLarge.topOnly()
    override val r1Bot = extraLarge.bottomOnly()

    override val r2 = large
    override val r2Top = large.topOnly()
    override val r2Bot = large.bottomOnly()

    override val r3 = large
    override val r3Top = large.topOnly()
    override val r3Bot = large.bottomOnly()

    override val r4 = large
    override val r4Top = large.topOnly()
    override val r4Bot = large.bottomOnly()
}

private fun CornerBasedShape.topOnly(): CornerBasedShape =
    copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)

private fun CornerBasedShape.bottomOnly(): CornerBasedShape =
    copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
