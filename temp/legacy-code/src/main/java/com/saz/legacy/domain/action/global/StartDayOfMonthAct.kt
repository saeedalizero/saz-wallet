package com.saz.wallet.domain.action.global

import com.saz.base.legacy.SharedPrefs
import com.saz.frp.action.FPAction
import com.saz.frp.then
import com.saz.legacy.SazWalletCtx
import javax.inject.Inject

class StartDayOfMonthAct @Inject constructor(
    private val sharedPrefs: SharedPrefs,
    private val sazWalletCtx: SazWalletCtx
) : FPAction<Unit, Int>() {

    override suspend fun Unit.compose(): suspend () -> Int = suspend {
        sharedPrefs.getInt(SharedPrefs.START_DATE_OF_MONTH, 1)
    } then { startDay ->
        sazWalletCtx.setStartDayOfMonth(startDay)
        startDay
    }
}
