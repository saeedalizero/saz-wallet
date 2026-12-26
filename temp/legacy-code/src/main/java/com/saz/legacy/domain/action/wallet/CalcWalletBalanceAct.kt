package com.saz.wallet.domain.action.wallet

import arrow.core.toOption
import com.saz.data.model.Account
import com.saz.data.model.AccountId
import com.saz.data.model.primitive.AssetCode
import com.saz.data.model.primitive.ColorInt
import com.saz.data.model.primitive.IconAsset
import com.saz.data.model.primitive.NotBlankTrimmedString
import com.saz.frp.action.FPAction
import com.saz.frp.action.thenFilter
import com.saz.frp.action.thenMap
import com.saz.frp.action.thenSum
import com.saz.frp.fixUnit
import com.saz.wallet.domain.action.account.AccountsAct
import com.saz.wallet.domain.action.account.CalcAccBalanceAct
import com.saz.wallet.domain.action.exchange.ExchangeAct
import com.saz.wallet.domain.pure.data.ClosedTimeRange
import com.saz.wallet.domain.pure.exchange.ExchangeData
import java.math.BigDecimal
import javax.inject.Inject

class CalcWalletBalanceAct @Inject constructor(
    private val accountsAct: AccountsAct,
    private val calcAccBalanceAct: CalcAccBalanceAct,
    private val exchangeAct: ExchangeAct,
) : FPAction<CalcWalletBalanceAct.Input, BigDecimal>() {

    override suspend fun Input.compose(): suspend () -> BigDecimal = recipe().fixUnit()

    private suspend fun Input.recipe(): suspend (Unit) -> BigDecimal =
        accountsAct thenFilter {
            withExcluded || it.includeInBalance
        } thenMap { account ->
            calcAccBalanceAct(
                CalcAccBalanceAct.Input(
                    account = Account(
                        id = AccountId(account.id),
                        name = NotBlankTrimmedString.from(account.name).getOrNull()
                            ?: error("account name cannot be blank"),
                        asset = AssetCode.from(account.currency ?: baseCurrency).getOrNull()
                            ?: error("account currency cannot be blank"),
                        color = ColorInt(account.color),
                        icon = account.icon?.let { IconAsset.from(it).getOrNull() },
                        includeInBalance = account.includeInBalance,
                        orderNum = account.orderNum,
                    ),
                    range = range
                )
            )
        } thenMap {
            exchangeAct(
                ExchangeAct.Input(
                    data = ExchangeData(
                        baseCurrency = baseCurrency,
                        fromCurrency = (it.account.asset.code).toOption(),
                        toCurrency = balanceCurrency
                    ),
                    amount = it.balance
                )
            )
        } thenSum {
            it.orNull() ?: BigDecimal.ZERO
        }

    @Suppress("DataClassDefaultValues")
    data class Input(
        val baseCurrency: String,
        val balanceCurrency: String = baseCurrency,
        val range: ClosedTimeRange? = null,
        val withExcluded: Boolean = false
    )
}
