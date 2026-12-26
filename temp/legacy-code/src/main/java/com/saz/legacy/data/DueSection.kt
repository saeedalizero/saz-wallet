package com.saz.legacy.data

import androidx.compose.runtime.Immutable
import com.saz.base.legacy.Transaction
import com.saz.wallet.domain.pure.data.IncomeExpensePair
import kotlinx.collections.immutable.ImmutableList

@Deprecated("Uses legacy Transaction")
@Immutable
data class LegacyDueSection(
    val trns: ImmutableList<Transaction>,
    val expanded: Boolean,
    val stats: IncomeExpensePair
)

@Deprecated("Legacy data model")
@Immutable
data class DueSection(
    val trns: ImmutableList<com.saz.data.model.Transaction>,
    val expanded: Boolean,
    val stats: IncomeExpensePair
)