package com.saz.categories

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.saz.legacy.SazWalletPreview
import com.saz.ui.R
import com.saz.ui.component.SazBottomActionBar
import com.saz.ui.component.expressivePress

@Composable
internal fun BoxWithConstraintsScope.CategoriesBottomBar(
    onClose: () -> Unit,
    onAddCategory: () -> Unit
) {
    SazBottomActionBar(onNavigateBack = onClose) {
        Button(
            shapes = ButtonDefaults.shapes(),
            onClick = onAddCategory,
            modifier = Modifier.weight(1f).expressivePress()
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(text = stringResource(R.string.add_category))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun PreviewBottomBar() {
    SazWalletPreview {
        CategoriesBottomBar(
            onAddCategory = {},
            onClose = {}
        )
    }
}
