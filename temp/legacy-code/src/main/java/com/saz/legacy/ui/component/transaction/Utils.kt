package com.saz.legacy.ui.component.transaction

import androidx.compose.runtime.Composable
import com.saz.data.model.Category
import com.saz.legacy.datamodel.Account
import com.saz.legacy.sazWalletCtx
import java.util.UUID

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun category(
    categoryId: UUID?,
    categories: List<Category>
): Category? {
    val targetId = categoryId ?: return null
    return sazWalletCtx().categoryMap[targetId] ?: categories.find { it.id.value == targetId }
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Composable
fun account(
    accountId: UUID?,
    accounts: List<Account>
): Account? {
    val targetId = accountId ?: return null
    return sazWalletCtx().accountMap[targetId] ?: accounts.find { it.id == targetId }
}
