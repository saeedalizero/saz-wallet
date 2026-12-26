package com.saz.ui.component

import androidx.compose.runtime.compositionLocalOf

/** True when a screen is hosted as a bottom-bar tab, so it hides its own back button. */
val LocalIsMainTab = compositionLocalOf { false }
