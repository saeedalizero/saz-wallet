package com.saz.legacy.datamodel.temp

import com.saz.data.db.entity.AccountEntity
import com.saz.legacy.datamodel.Account

fun AccountEntity.toLegacyDomain(): Account = Account(
    name = name,
    currency = currency,
    color = color,
    icon = icon,
    orderNum = orderNum,
    includeInBalance = includeInBalance,
    creditLimit = creditLimit,
    creditCardGroupId = creditCardGroupId,
    creditLimitShared = creditLimitShared,
    creditExchangeRate = creditExchangeRate,
    creditStatementDay = creditStatementDay,
    creditDueDay = creditDueDay,
    isSynced = isSynced,
    isDeleted = isDeleted,
    id = id
)
