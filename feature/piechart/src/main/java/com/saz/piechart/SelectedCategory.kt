package com.saz.piechart

import androidx.compose.runtime.Immutable
import com.saz.data.model.Category

@Immutable
data class SelectedCategory(
    val category: Category // null - Unspecified
)
