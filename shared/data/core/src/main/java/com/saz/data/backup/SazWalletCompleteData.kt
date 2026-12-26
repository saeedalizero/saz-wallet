package com.saz.data.backup

import androidx.annotation.Keep
import com.saz.data.db.entity.AccountEntity
import com.saz.data.db.entity.BudgetEntity
import com.saz.data.db.entity.CategoryEntity
import com.saz.data.db.entity.LoanEntity
import com.saz.data.db.entity.LoanRecordEntity
import com.saz.data.db.entity.PlannedPaymentRuleEntity
import com.saz.data.db.entity.SettingsEntity
import com.saz.data.db.entity.TagAssociationEntity
import com.saz.data.db.entity.TagEntity
import com.saz.data.db.entity.TransactionEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Keep
@Serializable
@Suppress("DataClassDefaultValues")
data class SazWalletCompleteData(
    @SerialName("accounts")
    val accounts: List<AccountEntity> = emptyList(),
    @SerialName("budgets")
    val budgets: List<BudgetEntity> = emptyList(),
    @SerialName("categories")
    val categories: List<CategoryEntity> = emptyList(),
    @SerialName("loanRecords")
    val loanRecords: List<LoanRecordEntity> = emptyList(),
    @SerialName("loans")
    val loans: List<LoanEntity> = emptyList(),
    @SerialName("plannedPaymentRules")
    val plannedPaymentRules: List<PlannedPaymentRuleEntity> = emptyList(),
    @SerialName("settings")
    val settings: List<SettingsEntity> = emptyList(),
    @SerialName("transactions")
    val transactions: List<TransactionEntity> = emptyList(),
    @SerialName("sharedPrefs")
    val sharedPrefs: HashMap<String, String> = HashMap(),
    @SerialName("tags")
    val tags: List<TagEntity> = emptyList(),
    @SerialName("tagAssociations")
    val tagAssociations: List<TagAssociationEntity> = emptyList()
)
