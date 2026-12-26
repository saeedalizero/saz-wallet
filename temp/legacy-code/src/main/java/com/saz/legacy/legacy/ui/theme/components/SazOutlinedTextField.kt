package com.saz.wallet.ui.theme.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.saz.design.l0_system.UI
import com.saz.legacy.SazWalletComponentPreview
import com.saz.legacy.utils.isNotNullOrBlank

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Suppress("ParameterNaming", "UnusedParameter")
@Composable
fun SazOutlinedTextField(
    modifier: Modifier = Modifier,
    value: TextFieldValue,
    hint: String?,
    hintColor: Color = UI.colors.gray,
    backgroundColor: Color = UI.colors.primary,
    emptyBorderColor: Color = UI.colors.gray,
    textColor: Color = UI.colors.pureInverse,
    cursorColor: Color = UI.colors.pureInverse,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    validateInput: (TextFieldValue) -> Boolean = { it.text.isNotNullOrBlank() },
    onValueChanged: (TextFieldValue) -> Unit
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChanged,
        shape = MaterialTheme.shapes.medium,
        placeholder = if (hint.isNotNullOrBlank()) {
            { Text(text = hint!!) }
        } else {
            null
        },
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = textColor,
            unfocusedTextColor = textColor,
            cursorColor = cursorColor,
            focusedBorderColor = backgroundColor,
            unfocusedBorderColor = emptyBorderColor,
            focusedPlaceholderColor = hintColor,
            unfocusedPlaceholderColor = hintColor
        )
    )
}

@Preview
@Composable
private fun PreviewOutlineTextField() {
    SazWalletComponentPreview {
        SazOutlinedTextField(
            modifier = Modifier.padding(horizontal = 24.dp),
            value = TextFieldValue(),
            hint = "Hint",
            onValueChanged = {}
        )
    }
}
