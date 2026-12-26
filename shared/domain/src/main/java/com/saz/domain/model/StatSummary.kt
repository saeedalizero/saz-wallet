package com.saz.domain.model

import com.saz.data.model.primitive.AssetCode
import com.saz.data.model.primitive.NonNegativeInt
import com.saz.data.model.primitive.PositiveDouble

data class StatSummary(
    val trnCount: NonNegativeInt,
    val values: Map<AssetCode, PositiveDouble>,
) {
    companion object {
        val Zero = StatSummary(
            values = emptyMap(),
            trnCount = NonNegativeInt.Zero
        )
    }
}