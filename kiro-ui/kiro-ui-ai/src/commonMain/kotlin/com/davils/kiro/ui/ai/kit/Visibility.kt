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

package com.davils.kiro.ui.ai.kit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize

@Stable
internal class Visibility(window: WindowInfo) {
    var isShown: Boolean by mutableStateOf(true)
        private set

    val modifier: Modifier = Modifier.onGloballyPositioned { coordinates ->
        isShown = isShown(bounds = coordinates.boundsInWindow(), window = window.containerSize)
    }
}

@Composable
internal fun rememberVisibility(): Visibility {
    val window = LocalWindowInfo.current
    return remember(window) { Visibility(window) }
}

internal fun isShown(bounds: Rect, window: IntSize): Boolean {
    val area = Rect(offset = Offset.Zero, size = window.toSize()).takeIf { window.width > 0 && window.height > 0 }
    val visible = bounds.intersect(area ?: bounds)
    return visible.width > 0f && visible.height > 0f
}
