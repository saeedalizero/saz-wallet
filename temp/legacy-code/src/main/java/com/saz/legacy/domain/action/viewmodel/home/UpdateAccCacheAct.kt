package com.saz.wallet.domain.action.viewmodel.home

import com.saz.frp.action.FPAction
import com.saz.legacy.SazWalletCtx
import com.saz.legacy.datamodel.Account
import javax.inject.Inject

class UpdateAccCacheAct @Inject constructor(
    private val sazWalletCtx: SazWalletCtx
) : FPAction<List<Account>, List<Account>>() {
    override suspend fun List<Account>.compose(): suspend () -> List<Account> = suspend {
        val accounts = this

        sazWalletCtx.accountMap.clear()
        sazWalletCtx.accountMap.putAll(accounts.map { it.id to it })

        accounts
    }
}
