package com.saz.design.api

import com.saz.design.SazContext

/**
 * Legacy design entry point. Colours, typography and shapes are no longer defined here: the
 * deprecated `UI.*` tokens are derived from the active Material 3 theme in `SazTheme`.
 */
@Deprecated("Old design system. Use `:saz-design` and Material3")
interface SazDesign {
    @Deprecated("Old design system. Use `:saz-design` and Material3")
    fun context(): SazContext
}
