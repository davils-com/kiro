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

package com.davils.kiro.ui.diagram.markdown

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.diagram.view.Diagram
import com.davils.kiro.ui.diagram.view.ParsedDiagram
import com.davils.kiro.ui.diagram.view.diagramStyle

@Composable
internal fun DiagramBlock(diagram: ParsedDiagram) {
    val style = diagramStyle()
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        ScrollArea(direction = ScrollDirection.Horizontal, label = style.label) {
            Diagram(diagram = diagram, style = style)
        }
    }
}
