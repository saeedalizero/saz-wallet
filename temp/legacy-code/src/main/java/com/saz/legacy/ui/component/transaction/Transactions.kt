package com.saz.legacy.ui.component.transaction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.saz.base.legacy.Transaction
import com.saz.base.legacy.TransactionHistoryItem
import com.saz.base.legacy.stringRes
import com.saz.design.system.SazMotion
import com.saz.design.system.SazSpacing
import com.saz.legacy.data.AppBaseData
import com.saz.legacy.data.LegacyDueSection
import com.saz.navigation.EditTransactionScreen
import com.saz.navigation.Navigation
import com.saz.navigation.navigation
import com.saz.ui.R
import com.saz.wallet.domain.data.TransactionHistoryDateDivider
import com.saz.wallet.ui.theme.components.SazIcon

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun LazyListScope.transactions(
    baseData: AppBaseData,

    upcoming: LegacyDueSection?,
    overdue: LegacyDueSection?,
    history: List<TransactionHistoryItem>,

    emptyStateTitle: String = stringRes(R.string.no_transactions),
    emptyStateText: String,

    dateDividerMarginTop: Dp? = null,
    lastItemSpacer: Dp? = null,
    shouldShowAccountSpecificColorInTransactions: Boolean,
    onPayOrGet: (Transaction) -> Unit,
    setUpcomingExpanded: (Boolean) -> Unit,
    setOverdueExpanded: (Boolean) -> Unit,
    onSkipTransaction: (Transaction) -> Unit = {},
    onSkipAllTransactions: (List<Transaction>) -> Unit = {}
) {
    upcomingSection(
        baseData = baseData,
        upcoming = upcoming,
        shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
        onPayOrGet = onPayOrGet,
        onSkipTransaction = onSkipTransaction,
        setExpanded = setUpcomingExpanded
    )

    overdueSection(
        baseData = baseData,
        overdue = overdue,

        onPayOrGet = onPayOrGet,
        onSkipTransaction = onSkipTransaction,
        onSkipAllTransactions = onSkipAllTransactions,
        shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
        setExpanded = setOverdueExpanded
    )

    historySection(
        baseData = baseData,

        history = history,
        shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
        dateDividerMarginTop = dateDividerMarginTop,
        onPayOrGet = onPayOrGet
    )

    if (
        (upcoming == null || upcoming.trns.isEmpty()) &&
        (overdue == null || overdue.trns.isEmpty()) &&
        history.isEmpty()
    ) {
        item {
            NoTransactionsEmptyState(
                emptyStateTitle = emptyStateTitle,
                emptyStateText = emptyStateText
            )
        }
    }

    scrollHackSpacer(lastItemSpacer = lastItemSpacer)
}

private fun LazyListScope.upcomingSection(
    baseData: AppBaseData,

    upcoming: LegacyDueSection?,
    shouldShowAccountSpecificColorInTransactions: Boolean,
    onPayOrGet: (Transaction) -> Unit,
    onSkipTransaction: (Transaction) -> Unit,
    setExpanded: (Boolean) -> Unit
) {
    if (upcoming == null) return // guard

    if (upcoming.trns.isNotEmpty()) {
        item(
            key = "upcoming_section"
        ) {
            SectionDivider(
                expanded = upcoming.expanded,
                setExpanded = setExpanded,
                title = stringRes(R.string.upcoming),
                titleColor = MaterialTheme.colorScheme.secondary,
                baseCurrency = baseData.baseCurrency,
                income = upcoming.stats.income.toDouble(),
                expenses = upcoming.stats.expense.abs().toDouble()
            )
        }

        if (upcoming.expanded) {
            trnItems(
                baseData = baseData,

                transactions = upcoming.trns,
                shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
                onPayOrGet = onPayOrGet,
                onSkipTransaction = onSkipTransaction
            )
        }
    }
}

private fun LazyListScope.overdueSection(
    baseData: AppBaseData,

    overdue: LegacyDueSection?,
    shouldShowAccountSpecificColorInTransactions: Boolean,
    onPayOrGet: (Transaction) -> Unit,
    onSkipTransaction: (Transaction) -> Unit,
    onSkipAllTransactions: (List<Transaction>) -> Unit,
    setExpanded: (Boolean) -> Unit
) {
    if (overdue == null) return

    if (overdue.trns.isNotEmpty()) {
        item(
            key = "overdue_section"
        ) {
            SectionDivider(
                expanded = overdue.expanded,
                setExpanded = setExpanded,
                title = stringRes(R.string.overdue),
                titleColor = MaterialTheme.colorScheme.error,
                baseCurrency = baseData.baseCurrency,
                income = overdue.stats.income.toDouble(),
                expenses = overdue.stats.expense.abs().toDouble()
            )
        }

        if (overdue.expanded) {
            item {
                // Tonal M3 button: legible in every theme without a light/dark branch.
                FilledTonalButton(
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .animateItem(placementSpec = SazMotion.placementSpring())
                        .padding(horizontal = SazSpacing.screenGutter)
                        .fillMaxWidth(),
                    onClick = { onSkipAllTransactions(overdue.trns) },
                ) {
                    Text(text = stringRes(R.string.skip_all))
                }
            }

            trnItems(
                baseData = baseData,

                transactions = overdue.trns,
                shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
                onPayOrGet = onPayOrGet,
                onSkipTransaction = onSkipTransaction
            )
        }
    }
}

private fun LazyListScope.trnItems(
    baseData: AppBaseData,

    transactions: List<Transaction>,
    shouldShowAccountSpecificColorInTransactions: Boolean,
    onPayOrGet: (Transaction) -> Unit,
    onSkipTransaction: (Transaction) -> Unit,
) {
    itemsIndexed(
        items = transactions,
        key = { _, transaction -> transaction.id }
    ) { index, transaction ->
        val nav = navigation()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateItem(placementSpec = SazMotion.placementSpring())
        ) {
            TransactionCard(
                baseData = baseData,

                transaction = transaction,
                shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
                onPayOrGet = onPayOrGet,
                onSkipTransaction = onSkipTransaction,
                isFirstInGroup = index == 0,
                isLastInGroup = index == transactions.lastIndex,
                spacingBefore = if (index == 0) 12.dp else 2.dp
            ) { trn ->
                onTransactionClick(
                    nav = nav,
                    transaction = trn
                )
            }
        }
    }
}

private fun LazyListScope.historySection(
    baseData: AppBaseData,

    history: List<TransactionHistoryItem>,
    shouldShowAccountSpecificColorInTransactions: Boolean,
    dateDividerMarginTop: Dp? = null,

    onPayOrGet: (Transaction) -> Unit
) {
    if (history.isNotEmpty()) {
        itemsIndexed(
            items = history,
            key = { _, item ->
                when (item) {
                    is Transaction -> item.id.toString()
                    is TransactionHistoryDateDivider -> item.date.toString()
                    else -> "unknown"
                }
            }
        ) { index, historyItem ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(placementSpec = SazMotion.placementSpring())
            ) {
                when (historyItem) {
                    is Transaction -> {
                        val nav = navigation()
                        val previousIsTransaction = history.getOrNull(index - 1) is Transaction
                        val nextIsTransaction = history.getOrNull(index + 1) is Transaction

                        TransactionCard(
                            baseData = baseData,
                            transaction = historyItem,
                            shouldShowAccountSpecificColorInTransactions = shouldShowAccountSpecificColorInTransactions,
                            onPayOrGet = onPayOrGet,
                            isFirstInGroup = !previousIsTransaction,
                            isLastInGroup = !nextIsTransaction,
                            spacingBefore = if (previousIsTransaction) 2.dp else 0.dp,
                        ) { trn ->
                            onTransactionClick(nav = nav, transaction = trn)
                        }
                    }

                    is TransactionHistoryDateDivider -> {
                        HistoryDateDivider(
                            date = historyItem.date,
                            spacerTop = dateDividerMarginTop
                                ?: if (historyItem == history.firstOrNull()) 24.dp else 32.dp,
                            baseCurrency = baseData.baseCurrency,
                            income = historyItem.income,
                            expenses = historyItem.expenses
                        )
                    }
                }
            }
        }
    }
}

private fun onTransactionClick(
    nav: Navigation,
    transaction: Transaction
) {
    nav.navigateTo(
        EditTransactionScreen(
            initialTransactionId = transaction.id,
            type = transaction.type
        )
    )
}

@Composable
private fun LazyItemScope.NoTransactionsEmptyState(
    emptyStateTitle: String,
    emptyStateText: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))

        SazIcon(
            icon = R.drawable.ic_notransactions,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = emptyStateTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            modifier = Modifier.padding(horizontal = 24.dp),
            text = emptyStateText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(96.dp))
    }
}

private fun LazyListScope.scrollHackSpacer(
    lastItemSpacer: Dp?,
) {
    item {
        // Callers with a floating bottom bar pass their own inset; the default keeps the last
        // card clear of the bottom edge on the remaining legacy screens.
        Spacer(Modifier.height(lastItemSpacer ?: 150.dp))
    }
}
