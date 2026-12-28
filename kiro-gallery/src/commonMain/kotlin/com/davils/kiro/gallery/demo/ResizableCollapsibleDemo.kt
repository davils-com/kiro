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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.ResizableState
import com.davils.kiro.ui.components.resizable.rememberResizableState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.linesScaledWithText

private const val SIDEBAR: Float = 30f
private const val CONTENT: Float = 70f
private const val MIN: Float = 20f

@Composable
internal fun ResizableCollapsibleDemo() {
    val state = rememberResizableState(SIDEBAR, CONTENT)
    val shape = RoundedCornerShape(theme.radii.md)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { toggleSidebar(state) }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("Show the sidebar".takeIf { state.isCollapsed(panel = 0) } ?: "Hide the sidebar")
        }
        ResizablePanelGroup(
            state = state,
            modifier = Modifier
                .size(width = 480.dp, height = 240.dp)
                .border(width = theme.borders.thin, color = theme.colors.stroke.default, shape = shape),
            isGripShown = true,
        ) {
            panel(minSize = MIN, isCollapsible = true, isContentKept = true) { Area(label = "Sidebar") }
            panel(minSize = MIN, isContentKept = true) { Area(label = "Content") }
        }
    }
}

private fun toggleSidebar(state: ResizableState) {
    if (state.isCollapsed(panel = 0)) {
        state.expand(panel = 0)
        return
    }
    state.collapse(panel = 0)
}

@Composable
private fun Area(label: String) {
    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        Text(
            text = label,
            modifier = Modifier.width(IntrinsicSize.Max),
            maxLines = 1.linesScaledWithText(),
            overflow = TextOverflow.Clip,
        )
    }
}
