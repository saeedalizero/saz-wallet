package com.saz.piechart

import androidx.compose.runtime.Immutable
import com.saz.base.legacy.Transaction
import com.saz.data.model.Category

@Immutable
data class CategoryAmount(
    val category: Category?,
    val amount: Double,
    val associatedTransactions: List<Transaction> = emptyList(),
    val isCategoryUnspecified: Boolean = false
)
