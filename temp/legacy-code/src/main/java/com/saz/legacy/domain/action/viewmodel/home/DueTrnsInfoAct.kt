package com.saz.wallet.domain.action.viewmodel.home

import com.saz.base.time.TimeProvider
import com.saz.data.model.Transaction
import com.saz.frp.action.FPAction
import com.saz.frp.lambda
import com.saz.frp.then
import com.saz.wallet.domain.action.account.AccountByIdAct
import com.saz.wallet.domain.action.exchange.ExchangeAct
import com.saz.wallet.domain.action.exchange.actInput
import com.saz.wallet.domain.action.transaction.DueTrnsAct
import com.saz.wallet.domain.pure.data.ClosedTimeRange
import com.saz.wallet.domain.pure.data.IncomeExpensePair
import com.saz.wallet.domain.pure.exchange.ExchangeTrnArgument
import com.saz.wallet.domain.pure.exchange.exchangeInBaseCurrency
import com.saz.wallet.domain.pure.transaction.expenses
import com.saz.wallet.domain.pure.transaction.incomes
import com.saz.wallet.domain.pure.transaction.sumTrns
import java.time.LocalDate
import javax.inject.Inject

class DueTrnsInfoAct @Inject constructor(
    private val dueTrnsAct: DueTrnsAct,
    private val accountByIdAct: AccountByIdAct,
    private val exchangeAct: ExchangeAct,
    private val timeProvider: TimeProvider
) : FPAction<DueTrnsInfoAct.Input, DueTrnsInfoAct.Output>() {

    override suspend fun Input.compose(): suspend () -> Output =
        suspend {
            range
        } then dueTrnsAct then { trns ->
            val dateNow = timeProvider.localDateNow()
            trns.filter {
                this.dueFilter(it, dateNow)
            }
        } then { dueTrns ->
            // We have due transactions in different currencies
            val exchangeArg = ExchangeTrnArgument(
                baseCurrency = baseCurrency,
                exchange = ::actInput then exchangeAct,
                getAccount = accountByIdAct.lambda()
            )

            Output(
                dueIncomeExpense = IncomeExpensePair(
                    income = sumTrns(
                        incomes(dueTrns),
                        ::exchangeInBaseCurrency,
                        exchangeArg
                    ),
                    expense = sumTrns(
                        expenses(dueTrns),
                        ::exchangeInBaseCurrency,
                        exchangeArg
                    )
                ),
                dueTrns = dueTrns
            )
        }

    data class Input(
        val range: ClosedTimeRange,
        val baseCurrency: String,
        val dueFilter: (Transaction, LocalDate) -> Boolean
    )

    data class Output(
        val dueIncomeExpense: IncomeExpensePair,
        val dueTrns: List<Transaction>
    )
}
