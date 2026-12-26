package com.saz.balance

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saz.base.legacy.Theme
import com.saz.design.l0_system.UI
import com.saz.design.l0_system.style
import com.saz.legacy.SazWalletPreview
import com.saz.legacy.data.model.Month
import com.saz.legacy.data.model.TimePeriod
import com.saz.legacy.utils.format
import com.saz.legacy.utils.shortenAmount
import com.saz.navigation.BalanceScreen
import com.saz.navigation.navigation
import com.saz.ui.R
import com.saz.ui.component.SazCloseButton
import com.saz.ui.component.SazSegment
import com.saz.ui.component.SazSegmentedRow
import com.saz.ui.component.chart.SazLineChart
import com.saz.wallet.ui.theme.components.BalanceRow
import com.saz.wallet.ui.theme.modal.ChoosePeriodModal
import com.saz.wallet.ui.theme.modal.ChoosePeriodModalData
import com.saz.wallet.ui.theme.wallet.PeriodSelector
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

val FAB_BUTTON_SIZE = 56.dp

@Composable
fun BoxWithConstraintsScope.BalanceScreen(screen: BalanceScreen) {
    val viewModel: BalanceViewModel = viewModel()
    val uiState = viewModel.uiState()

    UI(
        state = uiState,
        onEvent = viewModel::onEvent
    )
}

@Composable
private fun BoxWithConstraintsScope.UI(
    state: BalanceState,
    onEvent: (BalanceEvent) -> Unit = {}
) {
    var choosePeriodModal: ChoosePeriodModalData? by remember { mutableStateOf(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(20.dp))

        PeriodSelector(
            period = state.period,
            onPreviousMonth = { onEvent(BalanceEvent.OnPreviousMonth) },
            onNextMonth = { onEvent(BalanceEvent.OnNextMonth) },
            onShowChoosePeriodModal = {
                choosePeriodModal = ChoosePeriodModalData(
                    period = state.period
                )
            }
        )

        Spacer(Modifier.height(32.dp))

        CurrentBalance(
            currency = state.baseCurrencyCode,
            currentBalance = state.currentBalance
        )

        Spacer(Modifier.height(24.dp))

        BalanceHistorySection(state = state, onEvent = onEvent)

        Spacer(Modifier.height(32.dp))

        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 24.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        Spacer(Modifier.height(40.dp))

        BalanceAfterPlannedPayments(
            currency = state.baseCurrencyCode,
            currentBalance = state.currentBalance,
            plannedPaymentsAmount = state.plannedPaymentsAmount,
            balanceAfterPlannedPayments = state.balanceAfterPlannedPayments
        )

        Spacer(Modifier.height(32.dp))

        CloseButton()

        Spacer(Modifier.height(48.dp))
    }

    ChoosePeriodModal(
        modal = choosePeriodModal,
        dismiss = {
            choosePeriodModal = null
        }
    ) {
        onEvent(BalanceEvent.OnSetPeriod(it))
    }
}

@Composable
private fun CurrentBalance(
    currency: String,
    currentBalance: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.current_balance),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(8.dp))

            BalanceRow(
                currency = currency,
                balance = currentBalance,
                textColor = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun BalanceAfterPlannedPayments(
    currency: String,
    currentBalance: Double,
    plannedPaymentsAmount: Double,
    balanceAfterPlannedPayments: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Text(
                text = stringResource(R.string.balance_after_payments),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BalanceRow(
                    modifier = Modifier.weight(1f),
                    currency = currency,
                    balance = balanceAfterPlannedPayments,
                    balanceFontSize = 30.sp,
                    currencyFontSize = 18.sp,
                    currencyUpfront = false,
                    textColor = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${currentBalance.format(2)} $currency",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(4.dp))

                    val plusSign = if (plannedPaymentsAmount >= 0) "+" else ""
                    Text(
                        text = "${plusSign}${plannedPaymentsAmount.format(2)} $currency",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.CloseButton() {
    val nav = navigation()
    SazCloseButton(
        onClick = { nav.back() },
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .size(FAB_BUTTON_SIZE),
        tonal = true,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BalanceHistorySection(
    state: BalanceState,
    onEvent: (BalanceEvent) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = stringResource(R.string.balance_over_time),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(12.dp))

        SazSegmentedRow(modifier = Modifier.fillMaxWidth()) {
            BalanceHistoryRange.entries.forEachIndexed { index, range ->
                SazSegment(
                    selected = state.historyRange == range,
                    onClick = { onEvent(BalanceEvent.OnSetHistoryRange(range)) },
                    index = index,
                    count = BalanceHistoryRange.entries.size,
                ) {
                    Text(text = stringResource(range.labelRes))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        val dateFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }
        val values = remember(state.history) {
            state.history.map { it.amount.toFloat() }.toImmutableList()
        }
        SazLineChart(
            values = values,
            selectedIndex = state.selectedHistoryIndex,
            formatValue = { shortenAmount(it.toDouble()) },
            formatIndex = { index -> state.history.getOrNull(index)?.date?.format(dateFormatter).orEmpty() },
            onSelect = { onEvent(BalanceEvent.OnSelectHistoryPoint(it)) },
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.balance_history_rates_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun Preview(theme: Theme = Theme.LIGHT) {
    SazWalletPreview(theme) {
        UI(
            state = BalanceState(
                period = TimePeriod(month = Month.monthsList().first()),
                baseCurrencyCode = "BGN",
                currentBalance = 9326.55,
                balanceAfterPlannedPayments = 8426.0,
                plannedPaymentsAmount = -900.55,
                history = persistentListOf(),
                historyRange = BalanceHistoryRange.M3,
                selectedHistoryIndex = null,
            )
        )
    }
}

/** For screenshot testing */
@Composable
fun BalanceScreenUiTest(isDark: Boolean) {
    val theme = when (isDark) {
        true -> Theme.DARK
        false -> Theme.LIGHT
    }
    Preview(theme)
}