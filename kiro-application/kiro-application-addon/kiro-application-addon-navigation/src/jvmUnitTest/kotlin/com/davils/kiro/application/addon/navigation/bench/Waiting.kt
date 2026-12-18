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

package com.davils.kiro.application.addon.navigation.bench

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText

internal const val WAIT: Long = 5_000

private const val FRAMES: Int = 200

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.isShown(text: String): Boolean {
    val nodes = onAllNodesWithText(text).fetchSemanticsNodes()
    return nodes.isNotEmpty()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitFor(text: String) {
    waitUntil(timeoutMillis = WAIT) { isShown(text) }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.waitForGone(text: String) {
    waitUntil(timeoutMillis = WAIT) { !isShown(text) }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.framesUntil(condition: () -> Boolean) {
    repeat(FRAMES) { _ ->
        mainClock.advanceTimeByFrame()
        if (condition()) return
    }
    error("The condition was not reached within $FRAMES frames")
}
