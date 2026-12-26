package com.saz.design.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.saz.base.legacy.Theme
import com.saz.base.resource.AndroidResourceProvider
import com.saz.base.time.impl.DeviceTimeProvider
import com.saz.base.time.impl.StandardTimeConverter
import com.saz.design.SazContext
import com.saz.design.api.SazDesign
import com.saz.design.api.SazUI
import com.saz.design.api.systems.SazWalletDesign
import com.saz.design.l0_system.UI
import com.saz.ui.time.impl.AndroidDevicePreferences
import com.saz.ui.time.impl.SazTimeFormatter

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazComponentPreview(
    modifier: Modifier = Modifier,
    design: SazDesign = defaultDesign(),
    theme: Theme = Theme.LIGHT,
    content: @Composable BoxScope.() -> Unit
) {
    SazPreview(
        design = design,
        theme = theme
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(UI.colors.pure),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazPreview(
    design: SazDesign,
    theme: Theme = Theme.LIGHT,
    content: @Composable BoxWithConstraintsScope.() -> Unit
) {
    design.context().switchTheme(theme = theme)
    val timeProvider = DeviceTimeProvider()
    val timeConverter = StandardTimeConverter(timeProvider)
    SazUI(
        design = design,
        content = content,
        timeConverter = timeConverter,
        timeProvider = timeProvider,
        timeFormatter = SazTimeFormatter(
            resourceProvider = AndroidResourceProvider(LocalContext.current),
            timeProvider = timeProvider,
            converter = timeConverter,
            devicePreferences = AndroidDevicePreferences(LocalContext.current)
        )
    )
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun defaultDesign(): SazDesign = object : SazWalletDesign() {
    override fun context(): SazContext = object : SazContext() {
    }
}
