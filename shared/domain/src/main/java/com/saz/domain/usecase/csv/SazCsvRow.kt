package com.saz.domain.usecase.csv

import com.saz.base.model.TransactionType
import com.saz.data.model.AccountId
import com.saz.data.model.CategoryId
import com.saz.data.model.TransactionId
import com.saz.data.model.primitive.AssetCode
import com.saz.data.model.primitive.NonNegativeDouble
import com.saz.data.model.primitive.NotBlankTrimmedString
import com.saz.data.model.primitive.PositiveDouble
import java.time.Instant

// TODO: Fix Saz Explicit detekt false-positives
@SuppressWarnings("DataClassTypedIDs")
data class SazCsvRow(
    val date: Instant?,
    val title: NotBlankTrimmedString?,
    val category: CategoryId?,
    val account: AccountId,
    val amount: NonNegativeDouble,
    val currency: AssetCode,
    val type: TransactionType,
    val transferAmount: PositiveDouble?,
    val transferCurrency: AssetCode?,
    val toAccountId: AccountId?,
    val receiveAmount: PositiveDouble?,
    val receiveCurrency: AssetCode?,
    val description: NotBlankTrimmedString?,
    val dueData: Instant?,
    val id: TransactionId
) {
    companion object {
        val Columns = listOf(
            "Date",
            "Title",
            "Category",
            "Account",
            "Amount",
            "Currency",
            "Type",
            "Transfer Amount",
            "Transfer Currency",
            "To Account",
            "Receive Amount",
            "Receive Currency",
            "Description",
            "Due Date",
            "ID",
            "Account Credit Limit",
            "To Account Credit Limit",
            // Dual-currency card pairing (only Saz CSVs carry these; other wallets lack them).
            "Account Credit Group",
            "Account Credit Limit Shared",
            "Account Credit Exchange Rate",
            "To Account Credit Group",
            "To Account Credit Limit Shared",
            "To Account Credit Exchange Rate",
            "Account Credit Statement Day",
            "Account Credit Due Day",
            "To Account Credit Statement Day",
            "To Account Credit Due Day",
        )
    }
}