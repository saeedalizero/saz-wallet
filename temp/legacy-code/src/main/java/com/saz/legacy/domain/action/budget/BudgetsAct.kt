package com.saz.wallet.domain.action.budget

import com.saz.data.db.dao.read.BudgetDao
import com.saz.frp.action.FPAction
import com.saz.frp.action.thenMap
import com.saz.frp.then
import com.saz.legacy.datamodel.Budget
import com.saz.legacy.datamodel.temp.toLegacyDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject

class BudgetsAct @Inject constructor(
    private val budgetDao: BudgetDao
) : FPAction<Unit, ImmutableList<Budget>>() {
    override suspend fun Unit.compose(): suspend () -> ImmutableList<Budget> = suspend {
        budgetDao.findAll()
    } thenMap { it.toLegacyDomain() } then { it.toImmutableList() }
}
