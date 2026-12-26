package com.saz.legacy

import com.saz.base.legacy.stringRes
import com.saz.data.model.LoanType
import com.saz.legacy.datamodel.Loan
import com.saz.ui.R

fun Loan.humanReadableType(): String {
    return if (type == LoanType.BORROW) {
        stringRes(R.string.borrowed_uppercase)
    } else {
        stringRes(R.string.lent_uppercase)
    }
}
