package com.saz.wallet.domain.action.loan

import com.saz.data.db.dao.read.LoanDao
import com.saz.frp.action.FPAction
import com.saz.legacy.datamodel.Loan
import com.saz.legacy.datamodel.temp.toLegacyDomain
import java.util.UUID
import javax.inject.Inject

class LoanByIdAct @Inject constructor(
    private val loanDao: LoanDao
) : FPAction<UUID, Loan?>() {
    override suspend fun UUID.compose(): suspend () -> Loan? = suspend {
        loanDao.findById(this)?.toLegacyDomain()
    }
}
