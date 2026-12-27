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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput

private const val DOUBLE_CLICK: Long = 150L
private const val PAUSE: Long = 600L

internal fun centerOf(node: SemanticsNodeInteraction): Offset = node.fetchSemanticsNode().boundsInRoot.center

internal fun ComposeUiTest.clickAt(position: Offset) {
    onRoot().performMouseInput { click(position) }
    waitForIdle()
}

internal fun ComposeUiTest.doubleClickAt(position: Offset) {
    clickAt(position)
    mainClock.advanceTimeBy(DOUBLE_CLICK)
    clickAt(position)
}

internal fun ComposeUiTest.pressAt(position: Offset) {
    onRoot().performMouseInput {
        moveTo(position)
        press()
    }
    waitForIdle()
}

internal fun ComposeUiTest.release() {
    waitForIdle()
    onRoot().performMouseInput { release() }
    waitForIdle()
}

internal fun ComposeUiTest.rest() {
    waitForIdle()
    mainClock.advanceTimeBy(PAUSE)
    waitForIdle()
}
