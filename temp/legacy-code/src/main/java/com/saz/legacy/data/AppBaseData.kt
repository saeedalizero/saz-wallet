package com.saz.legacy.data

import androidx.compose.runtime.Immutable
import com.saz.data.model.Category
import com.saz.legacy.datamodel.Account
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class AppBaseData(
    val baseCurrency: String,
    val accounts: ImmutableList<Account>,
    val categories: ImmutableList<Category>
)
