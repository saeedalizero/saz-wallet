package com.saz.wallet.domain.action.viewmodel.transaction

import com.saz.base.legacy.Transaction
import com.saz.data.repository.TransactionRepository
import com.saz.frp.action.FPAction
import com.saz.frp.then
import com.saz.legacy.datamodel.toEntity
import javax.inject.Inject

class SaveTrnLocallyAct @Inject constructor(
    private val transactionRepo: TransactionRepository,
) : FPAction<Transaction, Unit>() {
    override suspend fun Transaction.compose(): suspend () -> Unit = {
        this.copy(
            isSynced = false
        ).toEntity()
    } then {
        transactionRepo::save then {}
    }
}
