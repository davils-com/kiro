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

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain

private const val CARD: String = "card"

private const val FIELD: String = "field"

@OptIn(ExperimentalTestApi::class)
class OwnKeyTest : FunSpec({
    test("an element takes a key while it has the focus itself, not while an element in it has it") {
        val keys = mutableListOf<Key>()
        runComposeUiTest {
            setContent {
                val card = Modifier.testTag(CARD).onOwnKeyEvent { event -> keys.add(event.key) }
                Box(modifier = card.focusable()) { Box(modifier = Modifier.testTag(FIELD).size(8.dp).focusable()) }
            }

            onNodeWithTag(FIELD).requestFocus()
            onNodeWithTag(FIELD).performKeyInput { pressKey(Key.Spacebar) }
            keys.shouldBeEmpty()
            onNodeWithTag(CARD).requestFocus()
            onNodeWithTag(CARD).performKeyInput { pressKey(Key.Spacebar) }
            keys shouldContain Key.Spacebar
        }
    }
})
