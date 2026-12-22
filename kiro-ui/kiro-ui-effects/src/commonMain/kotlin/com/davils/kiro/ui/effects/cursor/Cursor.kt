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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.effects.cursor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.components.primitive.interaction.isLeaving
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.effects.animatedcursor.CursorArrow
import com.davils.kore.core.annotation.DavilsInternal

private const val LABEL_PADDING_STEPS: Float = 2f
private const val LABEL_PADDING_VERTICAL_STEPS: Float = 0.5f
private const val GAP_STEPS: Float = 1f
private const val MESSAGE_WIDTH_STEPS: Float = 60f

/**
 * An area with a pointer of its own that follows the pointer of the system while it is over the area, with a name tag
 * and a message beside it, such as the cursor of a person who works in the same document.
 *
 * While [isReplacing] is true the drawn pointer takes the place of the pointer of the system, which the area hides
 * where the platform allows it, on the desktop; otherwise only the name tag and the message follow the pointer of the
 * system. The content stays as it is: it receives the pointer and the keyboard as without the cursor, and the cursor is
 * a picture only, hidden from a screen reader.
 *
 * @param modifier the modifier of the area.
 * @param name the name on the tag beside the pointer, or `null` for no tag.
 * @param message the message below the name tag, or `null` for none.
 * @param isReplacing whether the drawn pointer replaces the pointer of the system.
 * @param style the look of the cursor.
 * @param pointer the drawn pointer, whose top left corner is its tip; by default an arrow.
 * @param content the content of the area.
 * @since 1.0.0
 */
@Composable
public fun Cursor(
    modifier: Modifier = Modifier,
    name: String? = null,
    message: String? = null,
    isReplacing: Boolean = true,
    style: CursorStyle = cursorStyle(),
    pointer: @Composable () -> Unit = {
        CursorArrow(
            size = style.pointerSize,
            color = style.pointerColor,
            outline = style.outlineColor,
            outlineWidth = style.outlineWidth,
        )
    },
    content: @Composable () -> Unit,
) {
    val track = remember { PointerTrack() }
    val hidden = remember(isReplacing) { hiddenPointer().takeIf { isReplacing } }
    val hiding = hidden?.let { icon -> Modifier.pointerHoverIcon(icon = icon, overrideDescendants = true) } ?: Modifier
    val area = Modifier
        .pointerInput(track) { watchPointer(track) }
        .then(hiding)
    Box(modifier = modifier.then(area), propagateMinConstraints = true) {
        content()
        val figure: @Composable () -> Unit = {
            CursorFigure(name = name, message = message, isReplacing = isReplacing, style = style, pointer = pointer)
        }
        if (track.isInside) {
            Layout(
                content = figure,
                modifier = Modifier.matchParentSize().clearAndSetSemantics {},
                measurePolicy = remember(track) { followingPolicy(track) },
            )
        }
    }
}

private suspend fun PointerInputScope.watchPointer(track: PointerTrack) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            track.follow(position = change.position, isLeaving = event.isLeaving())
        }
    }
}

@Composable
private fun CursorFigure(
    name: String?,
    message: String?,
    isReplacing: Boolean,
    style: CursorStyle,
    pointer: @Composable () -> Unit,
) {
    Box(contentAlignment = AbsoluteAlignment.TopLeft) {
        if (isReplacing) pointer()
        Column(
            modifier = Modifier.absolutePadding(left = style.pointerSize, top = style.pointerSize),
            verticalArrangement = Arrangement.spacedBy(style.gap),
        ) {
            if (name != null) CursorTag(text = name, style = style)
            if (message != null) CursorMessage(text = message, style = style)
        }
    }
}

@Composable
private fun CursorTag(text: String, style: CursorStyle) {
    val tag = Modifier
        .surface(shape = style.labelShape, color = style.labelColor)
        .padding(style.labelPadding)
    Box(modifier = tag) { Text(text = text, style = style.labelTextStyle, color = style.labelContentColor) }
}

@Composable
private fun CursorMessage(text: String, style: CursorStyle) {
    val bubble = Modifier
        .widthIn(max = style.messageWidth)
        .surface(shape = style.messageShape, color = style.messageColor, border = style.messageBorder)
        .padding(style.labelPadding)
    Box(modifier = bubble) { Text(text = text, style = style.messageTextStyle, color = style.messageContentColor) }
}

private fun followingPolicy(track: PointerTrack): MeasurePolicy = MeasurePolicy { measurables, constraints ->
    val figure = measurables.map { measurable -> measurable.measure(Constraints()) }
    layout(width = constraints.minWidth, height = constraints.minHeight) {
        figure.forEach { placeable ->
            placeable.placeWithLayer(x = 0, y = 0) {
                translationX = track.x
                translationY = track.y
            }
        }
    }
}

internal fun defaultCursorStyle(theme: Theme): CursorStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    return CursorStyle(
        pointerSize = theme.sizes.md.icon,
        pointerColor = colors.accent.solid,
        outlineColor = colors.surface.raised,
        outlineWidth = theme.borders.thin,
        gap = theme.spacing(steps = GAP_STEPS),
        labelColor = colors.accent.solid,
        labelContentColor = colors.accent.onSolid,
        labelTextStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        labelPadding = PaddingValues(
            horizontal = theme.spacing(steps = LABEL_PADDING_STEPS),
            vertical = theme.spacing(steps = LABEL_PADDING_VERTICAL_STEPS),
        ),
        labelShape = theme.radii.shape(theme.radii.xl4),
        messageColor = colors.surface.raised,
        messageContentColor = colors.content.default,
        messageTextStyle = theme.textStyleOf(size = scale.sm),
        messageBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        messageShape = theme.radii.shape(theme.radii.lg),
        messageWidth = theme.spacing(steps = MESSAGE_WIDTH_STEPS),
    )
}
