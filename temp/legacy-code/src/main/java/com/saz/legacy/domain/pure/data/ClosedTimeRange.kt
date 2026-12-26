package com.saz.wallet.domain.pure.data

import com.saz.base.time.TimeProvider
import com.saz.legacy.utils.sazMinTime
import java.time.Instant

data class ClosedTimeRange(
    val from: Instant,
    val to: Instant,
) {
    companion object {
        fun allTimeSaz(
            timeProvider: TimeProvider,
        ): ClosedTimeRange = ClosedTimeRange(
            from = sazMinTime(),
            to = timeProvider.utcNow(),
        )

        fun to(to: Instant): ClosedTimeRange = ClosedTimeRange(
            from = sazMinTime(),
            to = to
        )
    }
}
