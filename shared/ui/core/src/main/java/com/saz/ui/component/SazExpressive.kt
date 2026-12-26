package com.saz.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Container for an Expressive connected button group (single choice). */
@Composable
fun SazSegmentedRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        content = content,
    )
}

/** One choice of a [SazSegmentedRow]; its shape morphs when pressed or selected. */
@Composable
fun RowScope.SazSegment(
    selected: Boolean,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier
            .weight(1f)
            .semantics { role = Role.RadioButton }.expressivePress(),
        shapes = when (index) {
            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(ToggleButtonDefaults.IconSpacing))
        }
        label()
    }
}

/** The shape-shifting Expressive loading indicator, sized for inline or full-screen use. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SazLoadingIndicator(modifier: Modifier = Modifier.size(48.dp)) {
    LoadingIndicator(modifier = modifier)
}
