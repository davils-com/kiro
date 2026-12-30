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

package com.davils.kiro.ui.components.resizable.junction.fixture

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.resizable.ResizablePanelGroup
import com.davils.kiro.ui.components.resizable.resizableStyle
import com.davils.kiro.ui.components.text.Text

internal const val SPLIT_SIZE: Float = 400f

private const val FULL: Float = 100f

@Composable
internal fun Split(
    panels: Panels,
    isGripShown: Boolean = true,
    snapDistance: Dp = 8.dp,
    minSize: Float = 0f,
    maxSize: Float = FULL,
) {
    ResizablePanelGroup(
        state = panels.columns,
        modifier = Modifier.size(SPLIT_SIZE.dp).testTag(TAG),
        isGripShown = isGripShown,
        style = resizableStyle().copy(snapDistance = snapDistance),
    ) {
        panel {
            ResizablePanelGroup(state = panels.left, orientation = Orientation.Vertical) {
                panel(maxSize = maxSize) { Text("tree") }
                panel { Text("outline") }
            }
        }
        panel {
            ResizablePanelGroup(state = panels.right, orientation = Orientation.Vertical) {
                panel(minSize = minSize) { Text("editor") }
                panel { Text("terminal") }
            }
        }
    }
}
