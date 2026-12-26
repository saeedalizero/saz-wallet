package com.saz.main

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingActionButtonMenuScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.saz.legacy.data.model.MainTab
import com.saz.ui.R

val FAB_BUTTON_SIZE = 56.dp
private val NavBarHeight = 64.dp

/**
 * Material 3 Expressive navigation: a [ShortNavigationBar] (Home/Accounts) plus a FAB. On Home the
 * FAB opens a [FloatingActionButtonMenu] of add-actions; on Accounts it adds an account.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    BackHandler(enabled = menuExpanded) { menuExpanded = false }

    if (menuExpanded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                .pointerInput(Unit) { detectTapGestures { menuExpanded = false } }
        )
    }

    ShortNavigationBar(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .testTag("main_nav_bar"),
    ) {
        ShortNavigationBarItem(
            selected = tab == MainTab.HOME,
            onClick = {
                menuExpanded = false
                selectTab(MainTab.HOME)
            },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_home),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.home)) },
            modifier = Modifier.testTag("home"),
        )
        ShortNavigationBarItem(
            selected = tab == MainTab.ACCOUNTS,
            onClick = {
                menuExpanded = false
                selectTab(MainTab.ACCOUNTS)
            },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_accounts),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.accounts)) },
            modifier = Modifier.testTag("accounts"),
        )
    }

    val addLabel = stringResource(R.string.add_transaction)
    FloatingActionButtonMenu(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(bottom = NavBarHeight),
        expanded = menuExpanded,
        button = {
            ToggleFloatingActionButton(
                modifier = Modifier
                    .testTag("fab_add")
                    .semantics { contentDescription = addLabel },
                checked = menuExpanded,
                onCheckedChange = {
                    when (tab) {
                        MainTab.HOME -> menuExpanded = it
                        MainTab.ACCOUNTS -> showAddAccountModal()
                    }
                },
            ) {
                val vector = if (checkedProgress > 0.5f) Icons.Rounded.Close else Icons.Rounded.Add
                Icon(
                    painter = rememberVectorPainter(vector),
                    contentDescription = null,
                    modifier = Modifier.animateIcon({ checkedProgress }),
                )
            }
        },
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingActionButtonMenuScope.AddOption(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
) {
    FloatingActionButtonMenuItem(
        modifier = Modifier.testTag("add_option_${label.lowercase()}"),
        onClick = onClick,
        icon = { Icon(painter = painterResource(icon), contentDescription = null) },
        text = { Text(text = label) },
    )
}
