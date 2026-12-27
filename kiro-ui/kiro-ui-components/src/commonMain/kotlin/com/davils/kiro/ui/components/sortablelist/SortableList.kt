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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.layout.GlideLabelKey
import com.davils.kiro.ui.components.primitive.layout.GlidingColumn
import com.davils.kiro.ui.components.primitive.layout.rememberGlideState
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.GripVertical
import com.davils.kiro.ui.icons.lucide.Lucide

private const val GAP_STEPS: Float = 1.5f
private const val GROUP_GAP_STEPS: Float = 3f
private const val ROW_PADDING_STEPS: Float = 1.5f
private const val ROW_GAP_STEPS: Float = 2f

/**
 * A list whose rows are brought into a new order, by dragging the handle of a row or with the keyboard.
 *
 * The list holds no data: it reports every move with [onMove], and the caller takes the entry out of its first place,
 * puts it in at the second and declares the rows anew. Space or Enter on a handle picks its row up, the arrow keys up
 * and down move it by one place, Space drops it and Escape puts it back where it was picked up. A row that is picked up
 * can also be placed with the handle of another row, which works with a click as well, so dragging is never the only
 * way. Every pick-up, move and drop is said to a screen reader with the name of the row and its place. A row glides to
 * its new place, and jumps when the motion is reduced. Rows in a group move within their group.
 *
 * @param onMove called with the place of a row among all rows before and after a move, counted from zero.
 * @param modifier the modifier of the list.
 * @param enabled whether rows can be moved.
 * @param style the look and the texts of the list.
 * @param handle the picture in the handle of a row, by default the grip icon of the style.
 * @param content the rows and groups, declared in the scope with [SortableListScope.item].
 * @since 1.0.0
 */
@Composable
public fun SortableList(
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: SortableListStyle = sortableListStyle(),
    handle: @Composable () -> Unit = { Icon(icon = style.handleIcon, contentDescription = null) },
    content: SortableListScope.() -> Unit,
) {
    val scope = SortableListScopeImpl().apply(content)
    val entries = scope.entries
    val labels = scope.labels
    val grab = remember { SortableGrab() }
    val glide = rememberGlideState()
    val controller = rememberUpdatedState(
        SortableController(entries = entries, grab = grab, glide = glide, style = style, onMove = onMove),
    )
    GlidingColumn(
        state = glide,
        gap = style.gap,
        motion = style.glide,
        modifier = modifier.announced(text = grab.spoken),
    ) {
        entries.forEachIndexed { index, entry ->
            val isLabelled = index == 0 || entries[index - 1].group != entry.group
            val label = labels[entry.group]?.takeIf { isLabelled }
            label?.let { text ->
                key(GlideLabelKey(entry.group)) {
                    GroupLabel(text = text, group = entry.group, isFirst = index == 0, style = style)
                }
            }
            key(entry.key) {
                SortableRow(
                    entry = entry,
                    isGrabbed = entry.key == grab.key,
                    isEnabled = enabled && entry.isEnabled,
                    controller = controller,
                    style = style,
                    handle = handle,
                )
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String, group: Int, isFirst: Boolean, style: SortableListStyle) {
    val above = (style.groupGap - style.gap).takeUnless { isFirst } ?: Dp.Hairline
    Text(
        text = text,
        modifier = Modifier.layoutId(GlideLabelKey(group)).padding(top = above),
        style = style.labelStyle,
        color = style.labelColor,
    )
}

@Composable
private fun SortableRow(
    entry: SortableEntry,
    isGrabbed: Boolean,
    isEnabled: Boolean,
    controller: State<SortableController>,
    style: SortableListStyle,
    handle: @Composable () -> Unit,
) {
    val color by animateColor(
        targetValue = style.grabbedColor.takeIf { isGrabbed } ?: style.rowColor,
        animationSpec = style.colorAnimation,
    )
    val border = style.grabbedBorder.takeIf { isGrabbed } ?: style.rowBorder
    val look = Modifier
        .layoutId(entry.key)
        .heightIn(min = style.rowHeight.scaledWithText())
        .surface(shape = style.rowShape, color = color, border = border)
        .padding(style.rowPadding)
    Row(
        modifier = look,
        horizontalArrangement = Arrangement.spacedBy(style.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Handle(entry = entry, isGrabbed = isGrabbed, isEnabled = isEnabled, controller = controller, style = style) {
            handle()
        }
        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(
                LocalContentColor provides style.contentColor,
                LocalTextStyle provides style.textStyle,
                content = entry.content,
            )
        }
    }
}

@Composable
private fun Handle(
    entry: SortableEntry,
    isGrabbed: Boolean,
    isEnabled: Boolean,
    controller: State<SortableController>,
    style: SortableListStyle,
    content: @Composable () -> Unit,
) {
    val named = Modifier.semantics {
        contentDescription = style.handleLabel(entry.label)
        selected = isGrabbed
    }
    val keys = Modifier.onPreviewKeyEvent { event ->
        event.type == KeyEventType.KeyDown && !event.isChord && controller.value.key(key = event.key, row = entry.key)
    }
    val dragging = Modifier.pointerInput(key1 = entry.key, key2 = isEnabled) {
        if (isEnabled) {
            try {
                detectDragGestures(
                    onDragStart = { controller.value.dragStart(entry.key) },
                    onDragEnd = { controller.value.dragEnd() },
                    onDragCancel = { controller.value.dragEnd() },
                    onDrag = { change, amount ->
                        change.consume()
                        controller.value.dragBy(amount.y)
                    },
                )
            } finally {
                controller.value.dragEnd()
            }
        }
    }
    Button(
        onClick = { controller.value.activate(entry.key) },
        modifier = named.then(keys).then(dragging),
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
        enabled = isEnabled,
        style = style.handle,
    ) { content() }
}

internal fun defaultSortableListStyle(theme: Theme): SortableListStyle {
    val colors = theme.colors
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val text = SortableListText(theme.formats)
    return SortableListStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        groupGap = theme.spacing(steps = GROUP_GAP_STEPS),
        labelStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        labelColor = colors.content.subtle,
        rowHeight = theme.sizes.lg.height,
        rowPadding = theme.spacing(steps = ROW_PADDING_STEPS),
        rowGap = theme.spacing(steps = ROW_GAP_STEPS),
        rowShape = theme.radii.shape(theme.radii.lg),
        rowColor = colors.surface.canvas,
        rowBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        grabbedColor = colors.fill.soft,
        grabbedBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        contentColor = colors.content.strong,
        handle = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        handleIcon = Lucide.GripVertical,
        glide = theme.spatialSpring(),
        colorAnimation = theme.colorTransition(),
        handleLabel = text::handle,
        grabbedText = text::grabbed,
        movedText = text::moved,
        droppedText = text::dropped,
        cancelledText = text::cancelled,
    )
}
