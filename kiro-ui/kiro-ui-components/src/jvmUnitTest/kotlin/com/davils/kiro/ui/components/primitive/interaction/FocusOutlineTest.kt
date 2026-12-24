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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val EDGE: Int = 0
private const val MIDDLE: Int = 10

private fun ComposeUiTest.outlined(width: Dp) {
    setContent {
        Themed {
            val source = remember { MutableInteractionSource() }
            val outline = Modifier.focusOutline(
                source = source,
                shape = RectangleShape,
                color = Color.Red,
                width = width,
            )
            val element = Modifier
                .testTag(TAG)
                .size(20.dp)
                .then(outline)
                .background(Color.Blue)
                .focusable(interactionSource = source)
            Box(modifier = element) { Box(Modifier.fillMaxSize().background(Color.Green)) }
        }
    }
}

class FocusOutlineTest : FunSpec({
    test("an outline lies over the background and the content of its element") {
        runComposeUiTest {
            outlined(width = 2.dp)
            pixelsOf(TAG)[EDGE, EDGE] shouldBe Color.Green

            onNodeWithTag(TAG).requestFocus()
            waitForIdle()
            pixelsOf(TAG)[EDGE, EDGE] shouldBe Color.Red
            pixelsOf(TAG)[MIDDLE, MIDDLE] shouldBe Color.Green
        }
    }

    test("an outline without a width draws nothing") {
        runComposeUiTest {
            outlined(width = 0.dp)
            onNodeWithTag(TAG).requestFocus()
            waitForIdle()
            pixelsOf(TAG)[EDGE, EDGE] shouldBe Color.Green
        }
    }
})
