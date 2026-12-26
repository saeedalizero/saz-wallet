package com.saz.legacy.data.model

import androidx.compose.runtime.Immutable
import com.saz.base.time.TimeProvider
import com.saz.data.model.IntervalType
import com.saz.legacy.forDisplay
import com.saz.legacy.incrementDate
import java.time.Instant

@Suppress("DataClassFunctions")
@Immutable
data class LastNTimeRange(
    val periodN: Int,
    val periodType: IntervalType,
) {
    fun fromDate(
        timeProvider: TimeProvider
    ): Instant = periodType.incrementDate(
        date = timeProvider.utcNow(),
        intervalN = -periodN.toLong()
    )

    fun forDisplay(): String =
        "$periodN ${periodType.forDisplay(periodN)}"
}
