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

package com.davils.kiro.ui.components.scrollarea

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.components.scrollarea.scrollbar.ScrollFrame
import com.davils.kiro.ui.components.scrollarea.scrollbar.overflows
import com.davils.kiro.ui.components.scrollarea.scrollbar.steadied
import com.davils.kiro.ui.components.scrollarea.scrollbar.wheelProxy

/**
 * Shows content that scrolls in one or both directions, with a themed scrollbar for each direction in which the
 * content overflows the area.
 *
 * A scrollbar takes its own space at the end or the bottom of the area. When the area scrolls only horizontally, or
 * only its horizontal direction overflows, the vertical mouse wheel scrolls horizontally.
 *
 * What a person only reads, such as a long text or a wide picture, needs a [label]: with one the area is a stop of the
 * Tab key while its content overflows. The arrows scroll it, and Page Up, Page Down, Home and End move it up and down.
 * Buttons, fields and links in an area are reached without it.
 *
 * @param modifier the modifier of the area.
 * @param direction the directions in which the content scrolls.
 * @param verticalState the state of the vertical scroll position.
 * @param horizontalState the state of the horizontal scroll position.
 * @param label the spoken name of the area, which makes it a stop of the Tab key while it scrolls, or `null` for an
 * area the keyboard does not stop at.
 * @param style the style of the scrollbars and of the ring around an area with the focus.
 * @param content the content.
 * @since 1.0.0
 */
@Composable
public fun ScrollArea(
    modifier: Modifier = Modifier,
    direction: ScrollDirection = ScrollDirection.Vertical,
    verticalState: ScrollState = rememberScrollState(),
    horizontalState: ScrollState = rememberScrollState(),
    label: String? = null,
    style: ScrollAreaStyle = scrollAreaStyle(),
    content: @Composable () -> Unit,
) {
    ScrollAreaLayout(
        modifier = modifier,
        direction = direction,
        verticalState = verticalState,
        horizontalState = horizontalState,
        label = label,
        style = style,
        viewport = Modifier,
        content = content,
    )
}

@Composable
internal fun ScrollAreaLayout(
    modifier: Modifier,
    direction: ScrollDirection,
    verticalState: ScrollState,
    horizontalState: ScrollState,
    label: String?,
    style: ScrollAreaStyle,
    viewport: Modifier,
    content: @Composable () -> Unit,
) {
    val isVertical = direction != ScrollDirection.Horizontal
    val isHorizontal = direction != ScrollDirection.Vertical
    val isOnlyHorizontalOverflowing = !verticalState.overflows() && horizontalState.overflows()
    val isWheelHorizontal = isHorizontal && (!isVertical || isOnlyHorizontalOverflowing)
    val wheel = wheelProxy(target = horizontalState, isEnabled = isWheelHorizontal)
    var area by remember { mutableStateOf(IntSize.Zero) }
    val vertical = adapterOf(state = verticalState, isScrollable = isVertical, area = area)
    val horizontal = adapterOf(state = horizontalState, isScrollable = isHorizontal, area = area)
    val stop = stopOf(
        label = label,
        vertical = verticalState.takeIf { vertical != null },
        horizontal = horizontalState.takeIf { horizontal != null },
        style = style,
    )
    ScrollFrame(
        vertical = vertical,
        horizontal = horizontal,
        modifier = modifier.onSizeChanged { size -> area = size }.then(stop),
        style = style,
    ) { gutter ->
        val down = Modifier.verticalScroll(verticalState).takeIf { isVertical } ?: Modifier
        val sideways = Modifier.horizontalScroll(horizontalState).takeIf { isHorizontal } ?: Modifier
        val frame = gutter.then(viewport)
        val scrolling = down.then(sideways).then(wheel)
        Box(modifier = frame.then(scrolling)) { content() }
    }
}

@Composable
private fun stopOf(
    label: String?,
    vertical: ScrollState?,
    horizontal: ScrollState?,
    style: ScrollAreaStyle,
): Modifier {
    val name = label.takeIf { vertical != null || horizontal != null } ?: return Modifier
    val step = with(LocalDensity.current) { style.keyStep.toPx() }
    val down = Modifier.movedByKeys { event -> vertical?.keyScrollOf(event = event, step = step) }
    val sideways = horizontal?.let { state -> Modifier.sideKeys(state = state, step = style.keyStep) } ?: Modifier
    return down.then(sideways).scrollStop(label = name, style = style)
}

@Composable
private fun adapterOf(state: ScrollState, isScrollable: Boolean, area: IntSize): ScrollbarAdapter? {
    val isShown = steadied(isOverflowing = state.overflows(), area = area)
    if (!isShown || !isScrollable) return null
    return rememberScrollbarAdapter(state)
}
