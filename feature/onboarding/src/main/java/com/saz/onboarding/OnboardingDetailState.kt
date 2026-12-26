package com.saz.onboarding

import androidx.compose.runtime.Immutable
import com.saz.data.model.Category
import com.saz.legacy.data.model.AccountBalance
import com.saz.wallet.domain.data.SazCurrency
import com.saz.wallet.domain.deprecated.logic.model.CreateAccountData
import com.saz.wallet.domain.deprecated.logic.model.CreateCategoryData
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class OnboardingDetailState(
    val currency: SazCurrency,
    val accounts: ImmutableList<AccountBalance>,
    val accountSuggestions: ImmutableList<CreateAccountData>,
    val categories: ImmutableList<Category>,
    val categorySuggestions: ImmutableList<CreateCategoryData>
)
