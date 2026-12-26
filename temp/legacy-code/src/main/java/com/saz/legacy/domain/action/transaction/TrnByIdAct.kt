package com.saz.wallet.domain.action.transaction

import com.saz.base.legacy.Transaction
import com.saz.data.model.TransactionId
import com.saz.data.repository.TransactionRepository
import com.saz.data.repository.mapper.TransactionMapper
import com.saz.frp.action.FPAction
import com.saz.frp.then
import com.saz.legacy.datamodel.temp.toLegacy
import java.util.UUID
import javax.inject.Inject

class TrnByIdAct @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val mapper: TransactionMapper
) : FPAction<UUID, Transaction?>() {
    override suspend fun UUID.compose(): suspend () -> Transaction? = suspend {
        this // transactionId
    } then {
        transactionRepo.findById(TransactionId(it))
    } then {
        it?.toLegacy(mapper)
    }
}
