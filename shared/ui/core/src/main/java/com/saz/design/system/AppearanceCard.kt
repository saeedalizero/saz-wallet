package com.saz.design.system

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.saz.design.system.colors.ColorShades
import com.saz.ui.R
import com.saz.ui.component.ExpressiveSwitch

/**
 * App-wide Material You controls: system wallpaper colors, compact density, and three-tone
 * circular accent palettes. Each row is a separate segmented surface with a 2dp inter-row gap.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceCard(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useDynamic = SazThemeController.useDynamicColor && dynamicSupported
    val accent = SazThemeController.accent
    var showAllPalettes by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (dynamicSupported) {
            AppearanceSegment(first = true, last = false) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = SazThemeController.useDynamicColor,
                            role = Role.Switch,
                            onValueChange = {
                                SazThemeController.setUseDynamicColor(context, it)
                            },
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        androidx.compose.material3.Text(
                            text = androidx.compose.ui.res.stringResource(R.string.use_system_color),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        androidx.compose.material3.Text(
                            text = androidx.compose.ui.res.stringResource(R.string.material_you_from_wallpaper),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ExpressiveSwitch(
                        checked = SazThemeController.useDynamicColor,
                        onCheckedChange = null,
                    )
                }
            }
        }

        AppearanceSegment(
            first = !dynamicSupported,
            last = useDynamic,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = SazThemeController.compactUi,
                        role = Role.Switch,
                        onValueChange = { SazThemeController.setCompactUi(context, it) },
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    androidx.compose.material3.Text(
                        text = androidx.compose.ui.res.stringResource(R.string.compact_ui),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    androidx.compose.material3.Text(
                        text = androidx.compose.ui.res.stringResource(R.string.compact_ui_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ExpressiveSwitch(
                    checked = SazThemeController.compactUi,
                    onCheckedChange = null,
                )
            }
        }

        AnimatedVisibility(visible = !useDynamic) {
            AppearanceSegment(first = false, last = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                ) {
                    androidx.compose.material3.Text(
                        text = androidx.compose.ui.res.stringResource(R.string.accent_color),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(14.dp))

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        val options = if (showAllPalettes) {
                            SazAccent.entries
                        } else {
                            SazAccent.entries.take(5)
                        }
                        options.forEach { option ->
                            AccentSwatch(
                                shades = option.shades,
                                name = option.name,
                                selected = option == accent,
                                onClick = {
                                    SazThemeController.setUseDynamicColor(context, false)
                                    SazThemeController.setAccent(context, option)
                                },
                            )
                        }
                        if (!showAllPalettes) {
                            MorePaletteButton(
                                onClick = { showAllPalettes = true },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSegment(
    first: Boolean,
    last: Boolean,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(
        topStart = if (first) 24.dp else 4.dp,
        topEnd = if (first) 24.dp else 4.dp,
        bottomEnd = if (last) 24.dp else 4.dp,
        bottomStart = if (last) 24.dp else 4.dp,
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        content = content,
    )
}

@Composable
private fun AccentSwatch(
    shades: ColorShades,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val ring = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(52.dp)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(shades.extraLight),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .background(shades.dark),
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .background(shades.light),
                )
            }
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .border(2.dp, ring, CircleShape),
            )
        }
    }
}

@Composable
private fun MorePaletteButton(
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.MoreHoriz,
            contentDescription = androidx.compose.ui.res.stringResource(R.string.more),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
