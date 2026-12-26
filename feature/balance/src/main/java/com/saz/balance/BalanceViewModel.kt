package com.saz.balance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.saz.base.time.TimeConverter
import com.saz.base.time.TimeProvider
import com.saz.legacy.data.model.TimePeriod
import com.saz.legacy.utils.ioThread
import com.saz.ui.ComposeViewModel
import com.saz.wallet.domain.action.settings.BaseCurrencyAct
import com.saz.wallet.domain.action.wallet.BalanceHistoryAct
import com.saz.wallet.domain.action.wallet.CalcWalletBalanceAct
import com.saz.wallet.domain.deprecated.logic.PlannedPaymentsLogic
import com.saz.wallet.domain.pure.wallet.BalancePoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@Stable
@HiltViewModel
class BalanceViewModel @Inject constructor(
    private val plannedPaymentsLogic: PlannedPaymentsLogic,
    private val sazContext: com.saz.legacy.SazWalletCtx,
    private val baseCurrencyAct: BaseCurrencyAct,
    private val calcWalletBalanceAct: CalcWalletBalanceAct,
    private val balanceHistoryAct: BalanceHistoryAct,
    private val timeProvider: TimeProvider,
    private val timeConverter: TimeConverter,
) : ComposeViewModel<BalanceState, BalanceEvent>() {

    private var period by mutableStateOf(sazContext.selectedPeriod)
    private var baseCurrencyCode by mutableStateOf("")
    private var currentBalance by mutableDoubleStateOf(0.0)
    private var plannedPaymentsAmount by mutableDoubleStateOf(0.0)
    private var balanceAfterPlannedPayments by mutableDoubleStateOf(0.0)
    private var numberOfMonthsAhead by mutableIntStateOf(1)
    private var history by mutableStateOf<ImmutableList<BalancePoint>>(persistentListOf())
    private var historyRange by mutableStateOf(BalanceHistoryRange.M3)
    private var selectedHistoryIndex by mutableStateOf<Int?>(null)

    @Composable
    override fun uiState(): BalanceState {
        LaunchedEffect(Unit) {
            start()
        }

        return BalanceState(
            period = period,
            balanceAfterPlannedPayments = balanceAfterPlannedPayments,
            currentBalance = currentBalance,
            baseCurrencyCode = baseCurrencyCode,
            plannedPaymentsAmount = plannedPaymentsAmount,
            history = history,
            historyRange = historyRange,
            selectedHistoryIndex = selectedHistoryIndex,
        )
    }

    override fun onEvent(event: BalanceEvent) {
        when (event) {
            is BalanceEvent.OnNextMonth -> nextMonth()
            is BalanceEvent.OnSetPeriod -> setTimePeriod(event.timePeriod)
            is BalanceEvent.OnPreviousMonth -> previousMonth()
            is BalanceEvent.OnSetHistoryRange -> changeHistoryRange(event.range)
            is BalanceEvent.OnSelectHistoryPoint -> selectedHistoryIndex = event.index
        }
    }

    private fun start(
        timePeriod: TimePeriod = sazContext.selectedPeriod
    ) {
        viewModelScope.launch {
            baseCurrencyCode = baseCurrencyAct(Unit)
            period = timePeriod

            currentBalance = calcWalletBalanceAct(
                CalcWalletBalanceAct.Input(baseCurrencyCode)
            ).toDouble()

            plannedPaymentsAmount = ioThread {
                plannedPaymentsLogic.plannedPaymentsAmountFor(
                    timePeriod.toRange(sazContext.startDayOfMonth, timeConverter, timeProvider)
                    // + positive if Income > Expenses else - negative
                ) * if (numberOfMonthsAhead >= 0) {
                    numberOfMonthsAhead.toDouble()
                } else {
                    1.0
                }
            }
            balanceAfterPlannedPayments =
                currentBalance + plannedPaymentsAmount

            loadHistory()
        }
    }

    private fun changeHistoryRange(range: BalanceHistoryRange) {
        historyRange = range
        selectedHistoryIndex = null
        viewModelScope.launch { loadHistory() }
    }

    private suspend fun loadHistory() {
        val today = timeProvider.localDateNow()
        val daily = ioThread {
            balanceHistoryAct(
                baseCurrency = baseCurrencyCode,
                from = today.minusMonths(historyRange.months),
            )
        }
        // Long ranges are sampled weekly so the chart stays readable; the last point is always today.
        history = if (daily.size > MAX_DAILY_POINTS) {
            daily.filterIndexed { index, _ ->
                index % DAYS_IN_WEEK == 0 || index == daily.lastIndex
            }.toImmutableList()
        } else {
            daily.toImmutableList()
        }
        selectedHistoryIndex = null
    }

    private fun setTimePeriod(timePeriod: TimePeriod) {
        start(timePeriod = timePeriod)
    }

    private fun nextMonth() {
        val month = period.month
        val year = period.year ?: com.saz.legacy.utils.dateNowUTC().year
        numberOfMonthsAhead += 1
        if (month != null) {
            start(
                timePeriod = month.incrementMonthPeriod(sazContext, 1L, year = year)
            )
        }
    }

    private fun previousMonth() {
        val month = period.month
        val year = period.year ?: com.saz.legacy.utils.dateNowUTC().year
        numberOfMonthsAhead -= 1
        if (month != null) {
            start(
                timePeriod = month.incrementMonthPeriod(sazContext, -1L, year = year)
            )
        }
    }

    private companion object {
        const val MAX_DAILY_POINTS = 120
        const val DAYS_IN_WEEK = 7
    }
}
