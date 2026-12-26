package com.saz.wallet.domain.action.loan

import com.saz.data.db.dao.read.LoanDao
import com.saz.frp.action.FPAction
import com.saz.frp.action.thenMap
import com.saz.frp.then
import com.saz.legacy.datamodel.Loan
import com.saz.legacy.datamodel.temp.toLegacyDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject

class LoansAct @Inject constructor(
    private val loanDao: LoanDao
) : FPAction<Unit, ImmutableList<Loan>>() {
    override suspend fun Unit.compose(): suspend () -> ImmutableList<Loan> = suspend {
        loanDao.findAll()
    } thenMap { it.toLegacyDomain() } then { it.toImmutableList() }
}
