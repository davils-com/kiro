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

package com.davils.kiro.ui.components.docking.fixture

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput

private const val STEPS: Int = 4

private fun hasRole(role: Role): SemanticsMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

internal fun ComposeUiTest.tab(name: String): SemanticsNodeInteraction = onNode(hasRole(Role.Tab) and hasText(name))

internal fun ComposeUiTest.icon(name: String): SemanticsNodeInteraction =
    onNode(hasRole(Role.Button) and hasContentDescription(name))

internal fun ComposeUiTest.body(name: String): SemanticsNodeInteraction = onNodeWithTag("count $name")

internal fun ComposeUiTest.count(name: String) {
    body(name).performClick()
    waitForIdle()
}

internal fun ComposeUiTest.counts(name: String, saved: Int, held: Int) {
    onNodeWithText("$name saved $saved held $held").assertExists()
}

internal fun ComposeUiTest.boundsOf(node: SemanticsNodeInteraction): Rect = node.fetchSemanticsNode().boundsInRoot

internal fun ComposeUiTest.lift(node: SemanticsNodeInteraction, to: Offset) {
    val start = boundsOf(node).center
    onNode(isRoot()).performMouseInput {
        moveTo(start)
        press()
        repeat(STEPS) { step -> moveTo(start + (to - start) * ((step + 1f) / STEPS)) }
    }
    waitForIdle()
}

internal fun ComposeUiTest.drop() {
    onNode(isRoot()).performMouseInput { release() }
    waitForIdle()
}

internal fun ComposeUiTest.drag(node: SemanticsNodeInteraction, to: Offset) {
    lift(node = node, to = to)
    drop()
}
