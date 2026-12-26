package com.saz.legacy

import android.view.View
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.saz.base.legacy.Theme
import com.saz.base.legacy.appContext
import com.saz.design.SazContext
import com.saz.design.api.SazDesign
import com.saz.design.api.sazContext
import com.saz.design.api.systems.SazWalletDesign
import com.saz.design.l0_system.UI
import com.saz.design.utils.SazPreview
import com.saz.domain.RootScreen
import com.saz.navigation.Navigation
import com.saz.navigation.NavigationRoot

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun sazWalletCtx(): SazWalletCtx = sazContext() as SazWalletCtx

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun rootView(): View = LocalView.current

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun rootActivity(): AppCompatActivity = LocalActivity.current as AppCompatActivity

@Composable
fun rootScreen(): RootScreen = LocalContext.current as RootScreen

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazWalletComponentPreview(
    theme: Theme = Theme.LIGHT,
    Content: @Composable BoxScope.() -> Unit
) {
    SazWalletPreview(
        theme = theme
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UI.colors.pure),
            contentAlignment = Alignment.Center
        ) {
            Content()
        }
    }
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazWalletPreview(
    theme: Theme = Theme.LIGHT,
    content: @Composable BoxWithConstraintsScope.() -> Unit
) {
    appContext = rootView().context
    SazPreview(
        theme = theme,
        design = appDesign(SazWalletCtx()),
    ) {
        NavigationRoot(navigation = Navigation()) {
            content()
        }
    }
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun appDesign(context: SazWalletCtx): SazDesign = object : SazWalletDesign() {
    override fun context(): SazContext = context
}
