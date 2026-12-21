/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.pinlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.layout.GlideLabelKey
import com.davils.kiro.ui.components.primitive.layout.GlidingColumn
import com.davils.kiro.ui.components.primitive.layout.rememberGlideState
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.selection.toggledIn
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pin
import com.davils.kiro.ui.icons.lucide.PinOff

private const val GAP_STEPS: Float = 1.5f
private const val GROUP_GAP_STEPS: Float = 3f
private const val ROW_PADDING_STEPS: Float = 1.5f
private const val ROW_START_STEPS: Float = 3f
private const val ROW_GAP_STEPS: Float = 2f
private const val PINNED_LABEL: Int = 0
private const val OTHERS_LABEL: Int = 1

/**
 * A list whose rows can be pinned: a pinned row moves into a section of its own above the others.
 *
 * The list holds no data: a press on the button of a row calls [onPinnedChange] with the pinned set changed, and the
 * caller keeps it. Pinned rows stand in the order they were declared in, below the label of the pinned section, and
 * the other rows below theirs; a section without rows is not shown, and neither are the labels while nothing is
 * pinned. A row glides to its new place, and jumps when the motion is reduced. The keyboard stays on the button of the
 * row that moved, and the change is said to a screen reader.
 *
 * @param T the type of the values that identify the rows.
 * @param pinned the values of the pinned rows.
 * @param onPinnedChange called with the new pinned set when a row is pinned or unpinned.
 * @param modifier the modifier of the list.
 * @param enabled whether rows can be pinned and unpinned.
 * @param style the look and the texts of the list.
 * @param indicator the picture in the button of a row, by default the pin icons of the style; it gets whether the row
 * is pinned.
 * @param content the rows, declared in the scope with [PinListScope.item].
 * @since 1.0.0
 */
@Composable
public fun <T : Any> PinList(
    pinned: Set<T>,
    onPinnedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: PinListStyle = pinListStyle(),
    indicator: @Composable (isPinned: Boolean) -> Unit = { isPinned ->
        Icon(icon = style.unpinIcon.takeIf { isPinned } ?: style.pinIcon, contentDescription = null)
    },
    content: PinListScope<T>.() -> Unit,
) {
    val entries = PinListScopeImpl<T>().apply(content).entries
    val sections = PinSections(values = entries) { entry -> entry.value in pinned }
    var spoken by remember { mutableStateOf("") }
    GlidingColumn(
        state = rememberGlideState(),
        gap = style.gap,
        motion = style.glide,
        modifier = modifier.announced(text = spoken),
    ) {
        sections.ordered.forEachIndexed { index, entry ->
            val isPinned = index < sections.pinned.size
            if (sections.isSplit && index == 0) {
                SectionLabel(text = style.pinnedLabel, index = PINNED_LABEL, style = style)
            }
            if (sections.isSplit && index == sections.pinned.size) {
                SectionLabel(text = style.othersLabel, index = OTHERS_LABEL, style = style)
            }
            key(entry.value) {
                PinRow(
                    entry = entry,
                    isPinned = isPinned,
                    isEnabled = enabled && entry.isEnabled,
                    style = style,
                    indicator = indicator,
                    onToggle = {
                        spoken = (style.unpinnedText.takeIf { isPinned } ?: style.pinnedText)(entry.label)
                        onPinnedChange(toggledIn(selected = pinned, value = entry.value, isMultiple = true))
                    },
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, index: Int, style: PinListStyle) {
    val above = (style.groupGap - style.gap).takeIf { index > 0 } ?: Dp.Hairline
    key(GlideLabelKey(index)) {
        Text(
            text = text,
            modifier = Modifier.layoutId(GlideLabelKey(index)).padding(top = above),
            style = style.labelStyle,
            color = style.labelColor,
        )
    }
}

@Composable
private fun <T : Any> PinRow(
    entry: PinEntry<T>,
    isPinned: Boolean,
    isEnabled: Boolean,
    style: PinListStyle,
    indicator: @Composable (isPinned: Boolean) -> Unit,
    onToggle: () -> Unit,
) {
    val color by animateColor(
        targetValue = style.pinnedColor.takeIf { isPinned } ?: style.rowColor,
        animationSpec = style.colorAnimation,
    )
    val label = (style.unpinLabel.takeIf { isPinned } ?: style.pinLabel)(entry.label)
    val border = style.pinnedBorder.takeIf { isPinned } ?: style.rowBorder
    val look = Modifier
        .layoutId(entry.value)
        .heightIn(min = style.rowHeight.scaledWithText())
        .surface(shape = style.rowShape, color = color, border = border)
        .padding(start = style.rowStart, top = style.rowPadding, end = style.rowPadding, bottom = style.rowPadding)
    Row(
        modifier = look,
        horizontalArrangement = Arrangement.spacedBy(style.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(
                LocalContentColor provides style.contentColor,
                LocalTextStyle provides style.textStyle,
                content = entry.content,
            )
        }
        Button(
            onClick = onToggle,
            modifier = Modifier.semantics { contentDescription = label },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
            enabled = isEnabled,
            style = style.button,
        ) { indicator(isPinned) }
    }
}

internal fun defaultPinListStyle(theme: Theme): PinListStyle {
    val colors = theme.colors
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val text = PinListText(theme.formats)
    val border = Border(width = theme.borders.thin, color = colors.stroke.default)
    return PinListStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        groupGap = theme.spacing(steps = GROUP_GAP_STEPS),
        labelStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        labelColor = colors.content.subtle,
        rowHeight = theme.sizes.lg.height,
        rowPadding = theme.spacing(steps = ROW_PADDING_STEPS),
        rowStart = theme.spacing(steps = ROW_START_STEPS),
        rowGap = theme.spacing(steps = ROW_GAP_STEPS),
        rowShape = theme.radii.shape(theme.radii.lg),
        rowColor = colors.surface.canvas,
        rowBorder = border,
        pinnedColor = colors.fill.soft,
        pinnedBorder = border,
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        contentColor = colors.content.strong,
        button = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        pinIcon = Lucide.Pin,
        unpinIcon = Lucide.PinOff,
        glide = theme.spatialSpring(),
        colorAnimation = theme.colorTransition(),
        pinnedLabel = ComponentTexts.pinList.pinned.text(theme.formats),
        othersLabel = ComponentTexts.pinList.others.text(theme.formats),
        pinLabel = text::pin,
        unpinLabel = text::unpin,
        pinnedText = text::pinned,
        unpinnedText = text::unpinned,
    )
}
