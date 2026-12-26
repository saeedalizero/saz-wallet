package com.saz.wallet.domain.action.account

import com.saz.data.db.dao.read.AccountDao
import com.saz.frp.action.FPAction
import com.saz.frp.then
import com.saz.legacy.datamodel.Account
import com.saz.legacy.datamodel.temp.toLegacyDomain
import java.util.UUID
import javax.inject.Inject

class AccountByIdAct @Inject constructor(
    private val accountDao: AccountDao
) : FPAction<UUID, Account?>() {
    @Deprecated("Legacy code. Don't use it, please.")
    override suspend fun UUID.compose(): suspend () -> Account? = suspend {
        this // accountId
    } then accountDao::findById then {
        it?.toLegacyDomain()
    }
}
