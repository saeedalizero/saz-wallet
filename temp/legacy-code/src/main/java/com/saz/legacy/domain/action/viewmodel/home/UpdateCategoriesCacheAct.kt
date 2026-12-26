package com.saz.wallet.domain.action.viewmodel.home

import com.saz.data.model.Category
import com.saz.frp.action.FPAction
import com.saz.legacy.SazWalletCtx
import javax.inject.Inject

class UpdateCategoriesCacheAct @Inject constructor(
    private val sazWalletCtx: SazWalletCtx
) : FPAction<List<Category>, List<Category>>() {
    override suspend fun List<Category>.compose(): suspend () -> List<Category> = suspend {
        val categories = this

        sazWalletCtx.categoryMap.clear()
        sazWalletCtx.categoryMap.putAll(categories.map { it.id.value to it })

        categories
    }
}
