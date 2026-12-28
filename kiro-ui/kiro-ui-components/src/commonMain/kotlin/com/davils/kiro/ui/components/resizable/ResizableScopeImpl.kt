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

package com.davils.kiro.ui.components.resizable

import androidx.compose.runtime.Composable

internal class ResizableScopeImpl : ResizableScope {
    private val collected = mutableListOf<ResizablePanel>()

    val panels: List<ResizablePanel> get() = collected.toList()

    override fun panel(
        minSize: Float,
        maxSize: Float,
        isCollapsible: Boolean,
        collapsedSize: Float,
        isContentKept: Boolean,
        key: Any?,
        content: @Composable () -> Unit,
    ) {
        require(minSize <= maxSize) { "A panel needs a minimum size below its maximum, not $minSize > $maxSize." }
        collected += ResizablePanel(
            key = key,
            limits = minSize..maxSize,
            isCollapsible = isCollapsible,
            collapsedSize = collapsedSize,
            isContentKept = isContentKept,
            content = content,
        )
    }
}
