package com.saz.design.utils

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.saz.design.l1_buildingBlocks.data.SazPadding

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun Modifier.sazPadding(sazPadding: SazPadding): Modifier {
    return this.padding(
        top = sazPadding.top ?: 0.dp,
        bottom = sazPadding.bottom ?: 0.dp,
        start = sazPadding.start ?: 0.dp,
        end = sazPadding.end ?: 0.dp
    )
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun padding(
    top: Dp? = null,
    start: Dp? = null,
    end: Dp? = null,
    bottom: Dp? = null
): SazPadding {
    return SazPadding(
        top = top,
        bottom = bottom,
        start = start,
        end = end
    )
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun padding(
    horizontal: Dp? = null,
    vertical: Dp? = null
): SazPadding {
    return SazPadding(
        top = vertical,
        bottom = vertical,
        start = horizontal,
        end = horizontal
    )
}

@Deprecated("Old design system. Use `:saz-design` and Material3")
fun padding(
    all: Dp? = null
): SazPadding {
    return SazPadding(
        top = all,
        bottom = all,
        start = all,
        end = all
    )
}
