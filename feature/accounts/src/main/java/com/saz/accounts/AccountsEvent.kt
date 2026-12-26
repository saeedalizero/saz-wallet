package com.saz.accounts

import com.saz.data.model.AccountId
import com.saz.legacy.data.model.AccountData
import com.saz.legacy.datamodel.Account
import com.saz.wallet.domain.deprecated.logic.model.CreateAccountData

sealed interface AccountsEvent {
    data class OnReorder(val reorderedList: List<AccountData>) :
        AccountsEvent
    data class OnReorderModalVisible(val reorderVisible: Boolean) : AccountsEvent
    data class OnCreateAccount(val data: CreateAccountData) : AccountsEvent
    data class OnEditAccount(val account: Account, val newBalance: Double) : AccountsEvent

    data class SaveCreditCard(val input: com.saz.legacy.data.model.CreditCardInput) : AccountsEvent
    data class PayCreditCard(val input: com.saz.legacy.data.model.CreditCardPaymentInput) : AccountsEvent

    @Suppress("DataClassTypedIDs")
    data class ResetCreditCard(val accountId: AccountId, val expectedOwed: Double) : AccountsEvent
    data object ClearCreditError : AccountsEvent
}
