package com.saz.navigation

import androidx.compose.runtime.Composable
import com.saz.design.system.SazMaterial3Theme

@Composable
fun SazPreview(
    dark: Boolean = false,
    content: @Composable () -> Unit,
) {
    NavigationRoot(navigation = Navigation()) {
        SazMaterial3Theme(dark = dark, isTrueBlack = false, content = content)
    }
}
