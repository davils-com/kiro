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

package com.davils.kiro.ui.components.sidebar.resize

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.sidebar.SidebarStyle
import com.davils.kiro.ui.core.accessibility.scaledWithText

private const val PERCENT: Float = 100f

@Immutable
internal class SidebarReach(
    val current: Dp,
    val least: Dp,
    val most: Dp,
    val collapsed: Dp?,
    val step: Dp,
    val scale: Float,
) {
    fun resize(state: SidebarState, width: Dp) {
        val limit = collapsed?.let { closed -> (closed + least) / 2 }
        val isClosed = limit != null && width < limit
        if (isClosed) {
            state.collapse()
            return
        }
        if (limit != null) state.show(isOpen = true)
        state.resize(width.coerceIn(minimumValue = least, maximumValue = most) / scale)
    }

    fun nudge(state: SidebarState, direction: Float) {
        val isOpening = collapsed != null && !state.isOpen
        if (!isOpening) resize(state = state, width = current + step * direction)
        if (isOpening && direction > 0f) state.show(isOpen = true)
    }

    override fun toString(): String = "SidebarReach($current in $least..$most)"
}

@Composable
internal fun reachOf(style: SidebarStyle, current: Dp, collapsed: Dp?): SidebarReach {
    val least = style.minWidth.scaledWithText()
    val most = maxOf(a = style.maxWidth.scaledWithText(), b = least)
    return SidebarReach(
        current = current,
        least = least,
        most = most,
        collapsed = collapsed,
        step = (most - least) * (style.handle.keyboardStep / PERCENT),
        scale = 1.dp.scaledWithText().value,
    )
}
