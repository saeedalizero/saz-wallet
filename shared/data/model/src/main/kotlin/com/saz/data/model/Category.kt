package com.saz.data.model

import com.saz.data.model.primitive.ColorInt
import com.saz.data.model.primitive.IconAsset
import com.saz.data.model.primitive.NotBlankTrimmedString
import com.saz.data.model.sync.Identifiable
import com.saz.data.model.sync.UniqueId
import java.util.UUID

@JvmInline
value class CategoryId(override val value: UUID) : UniqueId

data class Category(
    override val id: CategoryId,
    val name: NotBlankTrimmedString,
    val color: ColorInt,
    val icon: IconAsset?,
    override val orderNum: Double,
) : Identifiable<CategoryId>, Reorderable