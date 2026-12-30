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

package com.davils.kiro.application.addon.navigation.workspace.area.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewTrace

@Composable
internal fun Traced(view: String, trace: ViewTrace?, content: @Composable (Modifier) -> Unit) {
    trace?.begin(view)
    content(trace?.let { found -> Modifier.traced(view = view, trace = found) } ?: Modifier)
    trace?.end()
}

private fun Modifier.traced(view: String, trace: ViewTrace): Modifier {
    val measured = layout { measurable, constraints ->
        val placeable = trace.within(view) { measurable.measure(constraints) }
        layout(width = placeable.width, height = placeable.height) {
            trace.within(view) { placeable.place(x = 0, y = 0) }
        }
    }
    return measured.drawWithContent { trace.within(view) { drawContent() } }
}
