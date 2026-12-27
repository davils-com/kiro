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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.indicator.EdgeLayout
import com.davils.kiro.ui.components.primitive.indicator.IndicatorEdges
import com.davils.kiro.ui.components.primitive.indicator.IndicatorMark
import com.davils.kiro.ui.components.primitive.indicator.slidingIndicator
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.roving.RovingFocusEffect
import com.davils.kiro.ui.components.primitive.roving.rememberRovingFocus
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.state.resolve
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.textStyleOf
import kotlinx.coroutines.launch

private const val GAP_STEPS: Float = 2f
private const val PADDING_STEPS: Float = 3f
private const val INDENT_STEPS: Float = 3f

/**
 * The outline of a page: an entry for every heading, moved in by its level, of which the one of the section in view
 * is marked by an indicator that slides along the start edge.
 *
 * A click on an entry makes its section the one in view and, when the [state] has a scroll, brings the page there.
 * The entries are links in a list: the Tab key reaches the outline once, on the entry of the section in view, the
 * arrow keys move between the entries, Home and End reach the first and the last one, and Enter follows an entry.
 *
 * @param T the type of the keys that identify the sections.
 * @param state the state that knows the section in view and jumps to a section.
 * @param modifier the modifier of the outline.
 * @param title the title above the entries, or `null` for none.
 * @param onJump called with the key of an entry when it is followed, for a page that scrolls itself.
 * @param style the look of the outline.
 * @param content the entries, declared in the scope with [TableOfContentsScope.entry].
 * @since 1.0.0
 */
@Composable
public fun <T> TableOfContents(
    state: TableOfContentsState<T>,
    modifier: Modifier = Modifier,
    title: String? = ComponentTexts.tableOfContents.title.text(),
    onJump: (T) -> Unit = {},
    style: TableOfContentsStyle = tableOfContentsStyle(),
    content: TableOfContentsScope<T>.() -> Unit,
) {
    val entries = TableOfContentsScopeImpl<T>().apply(content).entries
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier.semantics { isTraversalGroup = true },
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        title?.let { text ->
            Text(
                text = text,
                modifier = Modifier.semantics { heading() },
                style = style.titleTextStyle,
                color = style.titleColor,
            )
        }
        Outline(entries = entries, active = state.active, style = style) { section ->
            scope.launch { state.jumpTo(section) }
            onJump(section)
        }
    }
}

@Composable
private fun <T> Outline(
    entries: List<TableOfContentsEntry<T>>,
    active: T?,
    style: TableOfContentsStyle,
    onFollow: (T) -> Unit,
) {
    val current = entries.indexOfFirst { entry -> entry.key == active }
    val enabled = List(entries.size) { true }
    val roving = rememberRovingFocus(entries.map { entry -> entry.key })
    val stop = rovingStop(preferred = roving.stop.takeIf { index -> index >= 0 } ?: current, isEnabled = enabled)
    val edges = remember { mutableStateOf(emptyList<IndicatorEdges>()) }
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Vertical,
        isReversed = false,
        isEnabled = { enabled },
        current = { stop },
        onTarget = roving::moveTo,
    )
    RovingFocusEffect(roving = roving, stop = stop)
    val mark = IndicatorMark(
        color = style.indicatorColor,
        shape = style.indicatorShape,
        thickness = style.indicatorThickness,
        length = Dp.Unspecified,
        isLeading = true,
    )
    val indicator = Modifier.slidingIndicator(
        target = edges.value.getOrNull(current),
        orientation = Orientation.Vertical,
        mark = mark,
        leading = style.indicatorLeading,
        trailing = style.indicatorTrailing,
    )
    val list = Modifier
        .then(keys)
        .drawBehind { drawTrack(style = style) }
        .then(indicator)
        .padding(start = maxOf(a = style.trackThickness, b = style.indicatorThickness))
    Layout(
        content = {
            entries.forEachIndexed { index, entry ->
                key(roving.keys[index]) {
                    OutlineEntry(
                        entry = entry,
                        isActive = index == current,
                        isTabbable = index == stop,
                        style = style,
                        modifier = roving.item(index),
                        onFollow = { onFollow(entry.key) },
                    )
                }
            }
        },
        modifier = list,
        measurePolicy = remember { EdgeLayout(orientation = Orientation.Vertical, gap = Dp.Hairline, edges = edges) },
    )
}

@Composable
private fun <T> OutlineEntry(
    entry: TableOfContentsEntry<T>,
    isActive: Boolean,
    isTabbable: Boolean,
    style: TableOfContentsStyle,
    modifier: Modifier,
    onFollow: () -> Unit,
) {
    val gate = rememberFocusGate()
    val source = remember { MutableInteractionSource() }
    val state = source.collectInteractionState(isSelected = isActive)
    val content by animateColor(targetValue = style.content.resolve(state), animationSpec = style.colorAnimation)
    val hover by animateColor(
        targetValue = style.hoverColor.takeIf { state.isHovered } ?: Color.Transparent,
        animationSpec = style.colorAnimation,
    )
    val following = Modifier.clickable(
        interactionSource = source,
        indication = null,
        role = Role.Button,
        onClick = gate.first(onFollow),
    )
    Box(
        modifier = modifier.then(
            Modifier
                .heightIn(min = style.entryHeight.scaledWithText())
                .surface(shape = style.entryShape, color = hover)
                .focusOutline(source = source, shape = style.entryShape)
                .then(gate.item(isTabbable))
                .hoverable(interactionSource = source)
                .pressableCursor()
                .focusAnchor()
                .then(following)
                .semantics { selected = isActive }
                .padding(start = style.entryPadding + style.indent * entry.depth, end = style.entryPadding),
        ),
        contentAlignment = Alignment.CenterStart,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides style.textStyle,
            content = entry.content,
        )
    }
}

private fun DrawScope.drawTrack(style: TableOfContentsStyle) {
    val thickness = style.trackThickness.toPx()
    val left = (size.width - thickness).takeIf { layoutDirection == LayoutDirection.Rtl } ?: 0f
    drawRect(
        color = style.trackColor,
        topLeft = Offset(x = left, y = 0f),
        size = Size(width = thickness, height = size.height),
    )
}

internal fun defaultTableOfContentsStyle(theme: Theme): TableOfContentsStyle {
    val colors = theme.colors
    val text = theme.typography.scale.sm
    return TableOfContentsStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        titleTextStyle = theme.textStyleOf(size = text, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        entryHeight = theme.sizes.sm.height,
        entryPadding = theme.spacing(steps = PADDING_STEPS),
        indent = theme.spacing(steps = INDENT_STEPS),
        entryShape = theme.radii.shape(theme.radii.sm),
        textStyle = theme.textStyleOf(size = text),
        content = StateValue(
            default = colors.content.subtle,
            hovered = colors.content.strong,
            selected = colors.content.strong,
        ),
        hoverColor = colors.fill.hover,
        trackColor = colors.stroke.default,
        trackThickness = theme.borders.thin,
        indicatorColor = colors.accent.solid,
        indicatorThickness = theme.borders.thick,
        indicatorShape = CircleShape,
        indicatorLeading = theme.springOf(theme.motion.indicator.leading),
        indicatorTrailing = theme.springOf(theme.motion.indicator.trailing),
        colorAnimation = theme.colorTransition(),
    )
}
