package com.saz.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saz.accounts.AccountsTab
import com.saz.base.model.TransactionType
import com.saz.categories.CategoriesScreen
import com.saz.design.system.SazMotion
import com.saz.home.HomeTab
import com.saz.legacy.SazWalletPreview
import com.saz.legacy.data.model.MainTab
import com.saz.legacy.sazWalletCtx
import com.saz.legacy.utils.onScreenStart
import com.saz.legacy.utils.rememberNotificationPermissionRequester
import com.saz.navigation.CategoriesScreen
import com.saz.navigation.EditPlannedScreen
import com.saz.navigation.EditTransactionScreen
import com.saz.navigation.MainScreen
import com.saz.navigation.navigation
import com.saz.settings.SettingsScreen
import com.saz.ui.component.LocalIsMainTab
import com.saz.wallet.domain.deprecated.logic.model.CreateAccountData
import com.saz.wallet.ui.theme.modal.edit.AccountModal
import com.saz.wallet.ui.theme.modal.edit.AccountModalData

/** Height of the floating bottom bar plus a gap, so snackbars sit above it. */
private val BottomBarSnackbarOffset = 88.dp

@ExperimentalAnimationApi
@ExperimentalFoundationApi
@Composable
fun BoxWithConstraintsScope.MainScreen(screen: MainScreen) {
    val viewModel: MainViewModel = viewModel()

    val currency by viewModel.currency.observeAsState("")

    // Android 13+ needs a runtime grant before any reminder can be shown.
    val requestNotificationPermission = rememberNotificationPermissionRequester()
    onScreenStart {
        viewModel.start(screen)
        requestNotificationPermission()
    }
    DisposableEffect(Unit) {
        viewModel.setSnackbarBottomOffset(BottomBarSnackbarOffset)
        onDispose { viewModel.setSnackbarBottomOffset(0.dp) }
    }

    val sazContext = sazWalletCtx()
    UI(
        screen = screen,
        tab = sazContext.mainTab,
        baseCurrency = currency,
        selectTab = viewModel::selectTab,
        onCreateAccount = viewModel::createAccount,
        onEditAccount = viewModel::editAccount,
    )
}

@ExperimentalAnimationApi
@ExperimentalFoundationApi
@Composable
private fun BoxWithConstraintsScope.UI(
    screen: MainScreen,
    tab: MainTab,

    baseCurrency: String,

    selectTab: (MainTab) -> Unit,
    onCreateAccount: (CreateAccountData) -> Unit,
    onEditAccount: (com.saz.legacy.datamodel.Account, Double) -> Unit,
) {
    // Hosted here (above the bottom bar) rather than inside AccountsTab so the modal's bottom
    // action row — and the amount keypad's "Enter" — aren't occluded by the BottomBar. Used for
    // the FAB "add account" flow. Credit cards use their own Material3 modal sheets.
    var accountModalData: AccountModalData? by remember { mutableStateOf(null) }

    // Tabs host their own legacy sheets. While one is open the tab is drawn above the bottom bar,
    // otherwise the bar covers the sheet's close/save row.
    val sheetOpen = sazWalletCtx().openModalCount > 0

    AnimatedContent(
        targetState = tab,
        modifier = Modifier.zIndex(if (sheetOpen) 1f else 0f),
        transitionSpec = {
            // Cross-slide: moving toward Accounts (higher ordinal) goes forward, back to Home reverses.
            val forward = targetState.ordinal > initialState.ordinal
            SazMotion.sharedAxisXEnter(forward) togetherWith SazMotion.sharedAxisXExit(forward)
        },
        label = "main-tab-transition"
    ) { currentTab ->
        // A real full-size box: AnimatedContent's own layout ignores Box alignment, which pinned
        // bottom sheets to the top of the screen.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            when (currentTab) {
                MainTab.HOME -> HomeTab()
                MainTab.ACCOUNTS -> AccountsTab()
                MainTab.CATEGORIES -> CompositionLocalProvider(LocalIsMainTab provides true) {
                    CategoriesScreen(screen = CategoriesScreen)
                }
                MainTab.SETTINGS -> CompositionLocalProvider(LocalIsMainTab provides true) {
                    SettingsScreen()
                }
            }
        }
    }

    val nav = navigation()
    BottomBar(
        tab = tab,
        selectTab = selectTab,

        onAddIncome = {
            nav.navigateTo(
                EditTransactionScreen(
                    initialTransactionId = null,
                    type = TransactionType.INCOME
                )
            )
        },
        onAddExpense = {
            nav.navigateTo(
                EditTransactionScreen(
                    initialTransactionId = null,
                    type = TransactionType.EXPENSE
                )
            )
        },
        onAddTransfer = {
            nav.navigateTo(
                EditTransactionScreen(
                    initialTransactionId = null,
                    type = TransactionType.TRANSFER
                )
            )
        },
        onAddPlannedPayment = {
            nav.navigateTo(
                EditPlannedScreen(
                    type = TransactionType.EXPENSE,
                    plannedPaymentRuleId = null
                )
            )
        },

        showAddAccountModal = {
            accountModalData = AccountModalData(
                account = null,
                balance = 0.0,
                baseCurrency = baseCurrency
            )
        }
    )

    AccountModal(
        modal = accountModalData,
        onCreateAccount = onCreateAccount,
        onEditAccount = onEditAccount,
        dismiss = {
            accountModalData = null
        }
    )
}

@ExperimentalAnimationApi
@ExperimentalFoundationApi
@Preview
@Composable
private fun PreviewMainScreen() {
    SazWalletPreview {
        UI(
            screen = MainScreen,
            tab = MainTab.HOME,
            baseCurrency = "BGN",
            selectTab = {},
            onCreateAccount = { },
            onEditAccount = { _, _ -> }
        )
    }
}
