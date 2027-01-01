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

package com.davils.kiro.ui.terminal.fixture

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalView
import com.davils.kiro.ui.terminal.view.TerminalViewState

internal fun painted(
    screen: TerminalScreen,
    marks: List<ScreenMark> = emptyList(),
    isFocused: Boolean = false,
    draft: String = "",
): PixelMap {
    val state = TerminalViewState(screen)
    state.marks = marks
    val pictures = mutableListOf<PixelMap>()
    runComposeUiTest {
        setContent {
            Themed {
                TerminalView(
                    state = state,
                    input = Heard(),
                    modifier = Modifier.size(width = 400.dp, height = 120.dp),
                )
            }
        }
        waitForIdle()
        if (isFocused) runOnIdle { state.focus() }
        runOnIdle { state.draft = draft }
        waitForIdle()
        val picture = onNodeWithContentDescription("Terminal").captureToImage()
        pictures += picture.toPixelMap()
    }
    return pictures.single()
}

internal fun PixelMap.differences(other: PixelMap): Int {
    val rows = 0 until height
    return rows.sumOf { y -> (0 until width).count { x -> this[x, y] != other[x, y] } }
}
