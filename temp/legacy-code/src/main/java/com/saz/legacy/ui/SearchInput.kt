package com.saz.legacy.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import com.saz.design.system.SazSpacing
import com.saz.ui.component.SazSearchField

/**
 * Legacy entry point kept for its call sites; renders the shared Material 3 [SazSearchField] so
 * every search box in the app looks and behaves the same.
 */
@Deprecated("Old design system. Use `:saz-design` and Material3")
@Suppress("UNUSED_PARAMETER")
@Composable
fun SearchInput(
    searchQueryTextFieldValue: TextFieldValue,
    hint: String,
    focus: Boolean = true,
    showClearIcon: Boolean = true,
    onSetSearchQueryTextField: (TextFieldValue) -> Unit
) {
    SazSearchField(
        value = searchQueryTextFieldValue,
        onValueChange = onSetSearchQueryTextField,
        modifier = Modifier.padding(horizontal = SazSpacing.screenGutter),
        placeholder = hint,
        requestFocus = focus,
    )
}
