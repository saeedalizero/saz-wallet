package com.saz.legacy.datamodel.temp

import com.saz.data.db.entity.CategoryEntity
import com.saz.legacy.datamodel.Category

fun CategoryEntity.toLegacyDomain(): Category = Category(
    name = name,
    color = color,
    icon = icon,
    orderNum = orderNum,
    isSynced = isSynced,
    isDeleted = isDeleted,
    id = id
)
