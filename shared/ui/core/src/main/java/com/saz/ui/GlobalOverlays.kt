package com.saz.ui

import androidx.compose.runtime.Composable
import com.saz.design.system.SazMaterial3Theme
import com.saz.ui.snackbar.SazSnackbarController
import com.saz.ui.snackbar.SazSnackbarHost
import com.saz.ui.time.impl.DateTimePicker

/**
 * Pickers and snackbars that must draw above every screen, themed like the app. Mounted once by
 * the root activity after the navigation host.
 */
@Composable
fun GlobalOverlays(
    dark: Boolean,
    isTrueBlack: Boolean,
    dateTimePicker: DateTimePicker,
    snackbarController: SazSnackbarController,
) {
    SazMaterial3Theme(dark = dark, isTrueBlack = isTrueBlack) {
        dateTimePicker.Content()
        SazSnackbarHost(controller = snackbarController)
    }
}
