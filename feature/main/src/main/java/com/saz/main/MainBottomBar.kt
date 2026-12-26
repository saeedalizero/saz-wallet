package com.saz.main

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.saz.legacy.data.model.MainTab
import com.saz.ui.R
import com.saz.ui.component.expressivePress

val FAB_BUTTON_SIZE = 56.dp

/**
 * Material 3 Expressive floating navigation: two pills of two destinations around a central FAB.
 * Only the selected destination shows its label; the pill springs open to make room for it.
 */
@Composable
fun BoxWithConstraintsScope.BottomBar(
    tab: MainTab,
    selectTab: (MainTab) -> Unit,

    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddTransfer: () -> Unit,
    onAddPlannedPayment: () -> Unit,

    showAddAccountModal: () -> Unit,
) {
    var menuExpanded by rememberSaveable { mutableStateOf(false) }
    val closeAnd: (() -> Unit) -> Unit = { action ->
        menuExpanded = false
        action()
    }
    val select: (MainTab) -> Unit = {
        menuExpanded = false
        selectTab(it)
    }
    BackHandler(enabled = menuExpanded) { menuExpanded = false }

    if (menuExpanded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
                .pointerInput(Unit) { detectTapGestures { menuExpanded = false } }
        )
    }

    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(
            visible = menuExpanded,
            enter = fadeIn() + scaleIn(bouncy(), transformOrigin = TransformOrigin(0.5f, 1f)),
            exit = fadeOut() + scaleOut(transformOrigin = TransformOrigin(0.5f, 1f)),
        ) {
            Column(
                modifier = Modifier.padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AddOption(R.drawable.ic_planned_payments, stringResource(R.string.add_planned_payment)) {
                    closeAnd(onAddPlannedPayment)
                }
                AddOption(R.drawable.ic_transfer, stringResource(R.string.add_transfer)) {
                    closeAnd(onAddTransfer)
                }
                AddOption(R.drawable.ic_expense, stringResource(R.string.add_expense)) {
                    closeAnd(onAddExpense)
                }
                AddOption(R.drawable.ic_income, stringResource(R.string.add_income)) {
                    closeAnd(onAddIncome)
                }
            }
        }

        Row(
            modifier = Modifier
                .testTag("main_nav_bar")
                .animateContentSize(animationSpec = bouncy<IntSize>()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NavPill {
                NavItem(tab == MainTab.HOME, Icons.Rounded.Home, stringResource(R.string.home), "home") {
                    select(MainTab.HOME)
                }
                NavItem(
                    tab == MainTab.ACCOUNTS,
                    Icons.Rounded.AccountBalanceWallet,
                    stringResource(R.string.accounts),
                    "accounts",
                ) {
                    select(MainTab.ACCOUNTS)
                }
            }
            AddFab(expanded = menuExpanded) {
                if (tab == MainTab.ACCOUNTS) showAddAccountModal() else menuExpanded = !menuExpanded
            }
            NavPill {
                NavItem(
                    tab == MainTab.CATEGORIES,
                    Icons.Rounded.Category,
                    stringResource(R.string.categories),
                    "categories",
                ) {
                    select(MainTab.CATEGORIES)
                }
                NavItem(
                    tab == MainTab.SETTINGS,
                    Icons.Rounded.Settings,
                    stringResource(R.string.settings),
                    "settings",
                ) {
                    select(MainTab.SETTINGS)
                }
            }
        }
    }
}

private fun <T> bouncy() = spring<T>(dampingRatio = 0.6f, stiffness = 500f)

@Composable
private fun NavPill(content: @Composable RowScope.() -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
    ) {
        Row(modifier = Modifier.padding(4.dp), content = content)
    }
}

@Composable
private fun NavItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "nav-container",
    )
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .testTag(tag)
            .clip(CircleShape)
            .background(container)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .height(48.dp)
            .widthIn(min = 44.dp)
            .padding(horizontal = if (selected) 14.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = content)
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(bouncy()) + fadeIn(),
            exit = shrinkHorizontally(bouncy()) + fadeOut(),
        ) {
            Text(
                modifier = Modifier.padding(start = 6.dp),
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun AddFab(expanded: Boolean, onClick: () -> Unit) {
    val rotation by animateFloatAsState(if (expanded) 135f else 0f, bouncy(), label = "fab-icon")
    val corner by animateDpAsState(if (expanded) 28.dp else 18.dp, bouncy(), label = "fab-shape")
    val addLabel = stringResource(R.string.add_new)
    Surface(
        modifier = Modifier
            .expressivePress()
            .size(FAB_BUTTON_SIZE)
            .testTag("fab_add"),
        onClick = onClick,
        // The bouncy spring overshoots; a corner size must never go negative.
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                modifier = Modifier.rotate(rotation),
                imageVector = Icons.Rounded.Add,
                contentDescription = addLabel,
            )
        }
    }
}

@Composable
private fun AddOption(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .expressivePress()
            .testTag("add_option_${label.lowercase()}"),
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painter = painterResource(icon), contentDescription = null)
            Text(text = label, style = MaterialTheme.typography.titleMedium)
        }
    }
}
