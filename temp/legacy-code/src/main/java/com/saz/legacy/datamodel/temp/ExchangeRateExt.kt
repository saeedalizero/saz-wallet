package com.saz.legacy.datamodel.temp

import com.saz.data.db.entity.ExchangeRateEntity
import com.saz.legacy.datamodel.ExchangeRate

fun ExchangeRateEntity.toLegacyDomain(): ExchangeRate = ExchangeRate(
    baseCurrency = baseCurrency,
    currency = currency,
    rate = rate
)
