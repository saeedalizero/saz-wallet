package com.saz.wallet.ui.theme.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.saz.design.l0_system.UI
import com.saz.legacy.SazWalletComponentPreview
import com.saz.legacy.legacy.ui.theme.components.iconActionLabel
import com.saz.ui.R
import com.saz.ui.component.SazCloseButton
import com.saz.wallet.ui.theme.Gradient

/** Legacy entry point; delegates to the shared [SazCloseButton] so every close affordance matches. */
@Composable
fun CloseButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SazCloseButton(
        onClick = onClick,
        modifier = modifier,
        tonal = true,
    )
}

@Composable
fun CircleButton(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    contentDescription: String? = null,
    backgroundColor: Color = UI.colors.pure,
    borderColor: Color = UI.colors.medium,
    tint: Color? = UI.colors.pureInverse,
    onClick: () -> Unit,
) {
    OutlinedIconButton(
        onClick = onClick,
        modifier = modifier,
        shapes = IconButtonDefaults.shapes(),
        border = BorderStroke(2.dp, borderColor),
        colors = IconButtonDefaults.outlinedIconButtonColors(containerColor = backgroundColor),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription ?: iconActionLabel(icon),
            tint = tint ?: Color.Unspecified,
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun CircleButtonFilled(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    contentDescription: String? = null,
    backgroundColor: Color = UI.colors.medium,
    tint: Color? = UI.colors.pureInverse,
    clickAreaPadding: Dp = 8.dp,
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = backgroundColor),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription ?: iconActionLabel(icon),
            tint = tint ?: Color.Unspecified,
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun CircleButtonFilledGradient(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    contentDescription: String? = null,
    iconPadding: Dp = 8.dp,
    backgroundGradient: Gradient = Gradient.solid(UI.colors.medium),
    tint: Color? = UI.colors.pureInverse,
    onClick: () -> Unit,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = backgroundGradient.startColor,
        ),
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription ?: iconActionLabel(icon),
            tint = tint ?: Color.Unspecified,
        )
    }
}

/** Legacy entry point; delegates to the shared M3 [com.saz.ui.component.BackButton]. */
@Composable
fun BackButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    com.saz.ui.component.BackButton(
        onClick = onClick,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun PreviewCloseButton() {
    SazWalletComponentPreview {
        CloseButton {
        }
    }
}

@Preview
@Composable
private fun PreviewCircleButtonFilled() {
    SazWalletComponentPreview {
        CircleButtonFilled(
            icon = R.drawable.ic_sort_by_alpha_24,
            onClick = {},
            clickAreaPadding = 12.dp,
        )
    }
}
