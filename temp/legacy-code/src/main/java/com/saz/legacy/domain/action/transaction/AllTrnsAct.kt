package com.saz.wallet.domain.action.transaction

import com.saz.data.model.Transaction
import com.saz.data.repository.TransactionRepository
import com.saz.frp.action.FPAction
import javax.inject.Inject

class AllTrnsAct @Inject constructor(
    private val transactionRepository: TransactionRepository
) : FPAction<Unit, List<Transaction>>() {
    override suspend fun Unit.compose(): suspend () -> List<Transaction> = suspend {
        transactionRepository.findAll()
    }
}
