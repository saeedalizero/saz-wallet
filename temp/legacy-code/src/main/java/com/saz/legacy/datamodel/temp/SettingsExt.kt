package com.saz.legacy.datamodel.temp

import com.saz.data.db.entity.SettingsEntity
import com.saz.legacy.datamodel.Settings

fun SettingsEntity.toLegacyDomain(): Settings = Settings(
    theme = theme,
    baseCurrency = currency,
    bufferAmount = bufferAmount.toBigDecimal(),
    name = name,
    id = id
)
