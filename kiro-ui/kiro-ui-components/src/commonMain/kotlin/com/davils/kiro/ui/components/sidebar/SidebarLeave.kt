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

package com.davils.kiro.ui.components.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun Modifier.leavingWindow(isGone: Boolean, width: State<Dp>): Modifier {
    val manager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    LaunchedEffect(isGone) { if (isGone && isFocused) manager.clearFocus(force = true) }
    val isLeaving by rememberUpdatedState(isGone)
    val isAway by remember(width) { derivedStateOf { isLeaving && width.value <= 0.dp } }
    val placed = Modifier.layout { measurable, constraints ->
        val panel = measurable.measure(constraints)
        layout(width = panel.width, height = panel.height) { if (!isAway) panel.place(x = 0, y = 0) }
    }
    val silence = Modifier.clearAndSetSemantics {}
    val spoken = silence.takeIf { isAway } ?: Modifier
    val watched = this.onFocusChanged { focus -> isFocused = focus.hasFocus }
    return watched.then(spoken).then(placed)
}
