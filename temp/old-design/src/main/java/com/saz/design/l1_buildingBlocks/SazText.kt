package com.saz.design.l1_buildingBlocks

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.saz.design.l1_buildingBlocks.data.SazPadding
import com.saz.design.utils.sazPadding
import com.saz.design.utils.thenIf

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun SazText(
    modifier: Modifier = Modifier,
    text: String,
    typo: TextStyle,
    padding: SazPadding? = null
) {
    Text(
        modifier = Modifier
            .thenIf(padding != null) {
                sazPadding(sazPadding = padding!!)
            }
            .then(modifier),
        text = text,
        style = typo,
    )
}
