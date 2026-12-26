package com.saz.wallet.domain.action.viewmodel.account

import arrow.core.toOption
import com.saz.base.time.TimeConverter
import com.saz.base.time.TimeProvider
import com.saz.data.model.Account
import com.saz.data.model.isSecondaryCreditCurrency
import com.saz.frp.action.FPAction
import com.saz.frp.action.thenMap
import com.saz.frp.then
import com.saz.legacy.data.model.latestStatementDate
import com.saz.legacy.utils.atEndOfDay
import com.saz.wallet.domain.action.account.CalcAccBalanceAct
import com.saz.wallet.domain.action.account.CalcAccIncomeExpenseAct
import com.saz.wallet.domain.action.exchange.ExchangeAct
import com.saz.wallet.domain.pure.data.ClosedTimeRange
import com.saz.wallet.domain.pure.exchange.ExchangeData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.math.BigDecimal
import javax.inject.Inject

class AccountDataAct @Inject constructor(
    private val exchangeAct: ExchangeAct,
    private val calcAccBalanceAct: CalcAccBalanceAct,
    private val calcAccIncomeExpenseAct: CalcAccIncomeExpenseAct,
    private val timeProvider: TimeProvider,
    private val timeConverter: TimeConverter,
) : FPAction<AccountDataAct.Input, ImmutableList<com.saz.legacy.data.model.AccountData>>() {

    override suspend fun Input.compose(): suspend () -> ImmutableList<com.saz.legacy.data.model.AccountData> = suspend {
        accounts
    } thenMap { acc ->
        val balance = calcAccBalanceAct(
            CalcAccBalanceAct.Input(
                account = acc
            )
        ).balance

        val balanceBaseCurrency = if (acc.asset.code != baseCurrency) {
            exchangeAct(
                ExchangeAct.Input(
                    data = ExchangeData(
                        baseCurrency = baseCurrency,
                        fromCurrency = acc.asset.code.toOption()
                    ),
                    amount = balance
                )
            ).orNull()
        } else {
            null
        }

        val incomeExpensePair = calcAccIncomeExpenseAct(
            CalcAccIncomeExpenseAct.Input(
                account = acc,
                range = range,
                includeTransfersInCalc = includeTransfersInCalc
            )
        ).incomeExpensePair

        com.saz.legacy.data.model.AccountData(
            account = acc,
            balance = balance.toDouble(),
            balanceBaseCurrency = balanceBaseCurrency?.toDouble(),
            monthlyIncome = incomeExpensePair.income.toDouble(),
            monthlyExpenses = incomeExpensePair.expense.toDouble(),
            statementOwed = statementOwed(acc, accounts),
        )
    } then {
        it.toImmutableList()
    }

    /**
     * What is still unpaid from the card's latest closed statement: the debt at the end of the
     * statement day minus everything paid into the card since. Null for non-card accounts and
     * cards without a billing cycle. A second-currency ledger follows its main card's cycle.
     */
    private suspend fun statementOwed(account: Account, all: List<Account>): Double? {
        val cycleOwner = if (account.isSecondaryCreditCurrency) {
            all.firstOrNull { it.id == account.creditCardGroupId } ?: account
        } else {
            account
        }
        val statementDay = cycleOwner.creditStatementDay
            ?.takeIf { account.creditLimit != null && cycleOwner.creditDueDay != null }
            ?: return null

        val now = timeProvider.utcNow()
        val statementDate = latestStatementDate(timeProvider.localDateNow(), statementDay)
        val statementEnd = with(timeConverter) { statementDate.atEndOfDay().toUTC() }.coerceAtMost(now)

        val balanceAtStatement = calcAccBalanceAct(
            CalcAccBalanceAct.Input(account = account, range = ClosedTimeRange.to(statementEnd))
        ).balance
        val paidSince = if (statementEnd < now) {
            calcAccIncomeExpenseAct(
                CalcAccIncomeExpenseAct.Input(
                    account = account,
                    range = ClosedTimeRange(from = statementEnd, to = now),
                    includeTransfersInCalc = true,
                )
            ).incomeExpensePair.income
        } else {
            BigDecimal.ZERO
        }
        return (balanceAtStatement.negate() - paidSince).max(BigDecimal.ZERO).toDouble()
    }

    data class Input(
        val accounts: ImmutableList<com.saz.data.model.Account>,
        val baseCurrency: String,
        val range: ClosedTimeRange,
        val includeTransfersInCalc: Boolean = false
    )
}
