package com.saz.design.api.systems

import com.saz.design.api.SazDesign

/**
 * Legacy design-system root. It used to own a Raleway/Open Sans type scale, a fixed palette and
 * its own corner radii; all of that now comes from the Material 3 theme through the bridge in
 * `SazTheme`, so only the context hook remains.
 */
@Deprecated("Old design system. Use `:saz-design` and Material3")
abstract class SazWalletDesign : SazDesign
