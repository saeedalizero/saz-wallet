package com.saz.domain.legacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.saz.design.SAZ_COLOR_PICKER_COLORS_FREE
import com.saz.design.SAZ_COLOR_PICKER_COLORS_PREMIUM
import com.saz.design.l0_system.style
import com.saz.design.system.readableContentColor
import com.saz.design.utils.densityScope
import com.saz.design.utils.thenIf
import com.saz.frp.test.TestingContext
import com.saz.legacy.frp.onScreenStart
import com.saz.ui.R
import kotlinx.coroutines.launch

@Deprecated("Old design system. Use `:saz-design` and Material3")
private data class SazColor(
    val color: Color,
    val premium: Boolean
)

@Deprecated("Old design system. Use `:saz-design` and Material3")
@Suppress("ParameterNaming")
@Composable
fun ColumnScope.SazColorPicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit
) {
    Text(
        modifier = Modifier.padding(horizontal = 32.dp),
        text = stringResource(R.string.choose_color),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(Modifier.height(8.dp))

    val freeSazColors = SAZ_COLOR_PICKER_COLORS_FREE
        .map {
            SazColor(
                color = it,
                premium = false
            )
        }

    val premiumSazColors = SAZ_COLOR_PICKER_COLORS_PREMIUM
        .map {
            SazColor(
                color = it,
                premium = true
            )
        }

    val sazColors = freeSazColors + premiumSazColors

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    densityScope {
        onScreenStart {
            if (TestingContext.inTest) return@onScreenStart // listState.scrollToItem breaks the tests
            // java.lang.IllegalStateException: pending composition has not been applied

            val selectedColorIndex = sazColors.indexOfFirst { it.color == selectedColor }
            if (selectedColorIndex != -1) {
                coroutineScope.launch {
                    listState.scrollToItem(
                        index = selectedColorIndex,
                        scrollOffset = 0
                    )
                }
            }
        }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        state = listState
    ) {
        items(
            count = sazColors.size
        ) { index ->
            ColorItem(
                index = index,
                sazColor = sazColors[index],
                selectedColor = selectedColor,
                onSelected = {
                    onColorSelected(it.color)
                }
            )
        }
    }
}

@Composable
@Suppress("ParameterNaming", "UnusedParameter")
private fun ColorItem(
    index: Int,
    sazColor: SazColor,
    selectedColor: Color,
    onSelected: (SazColor) -> Unit
) {
    val color = sazColor.color
    val selected = color == selectedColor
    val ring = MaterialTheme.colorScheme.onSurface
    val name = stringResource(R.string.color_option, index + 1)

    // 48dp radio option around a 40dp swatch; the selected one gets a ring and a check.
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton) { onSelected(sazColor) }
            .semantics { contentDescription = name }
            .testTag("color_item_${sazColor.color.value}"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color, CircleShape)
                .thenIf(selected) {
                    border(width = 3.dp, color = ring, CircleShape)
                },
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = readableContentColor(color),
                )
            }
        }
    }
}
