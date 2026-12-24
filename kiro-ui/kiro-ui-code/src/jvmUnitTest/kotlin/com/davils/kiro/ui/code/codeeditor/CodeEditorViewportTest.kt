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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.code.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LINES: Int = 200
private const val LINE: Int = 90
private const val LENGTH: Int = 5

class CodeEditorViewportTest : FunSpec({
    test("without an editor it stands at the start and does nothing") {
        val viewport = CodeEditorViewport()

        viewport.scrollTo(LINE)
        viewport.requestFocus()

        viewport.firstVisible shouldBe 0
        viewport.isScrollable shouldBe false
        viewport.isAtEnd shouldBe true
    }

    test("it brings a line to the top, tells which one is there and gives the editor the focus") {
        val viewport = CodeEditorViewport()
        val state = TextFieldState(initialText = List(LINES) { "line" }.joinToString(separator = "\n"))

        runComposeUiTest {
            setContent { Themed { CodeEditor(state = state, viewport = viewport) } }
            waitForIdle()
            viewport.isScrollable shouldBe true
            viewport.isAtEnd shouldBe false

            viewport.scrollTo(LINE * LENGTH + 2)
            waitForIdle()
            viewport.firstVisible shouldBe LINE * LENGTH

            viewport.scrollTo(Int.MAX_VALUE)
            waitForIdle()
            viewport.isAtEnd shouldBe true

            viewport.requestFocus()
            waitForIdle()
            onNodeWithContentDescription("Code").assertIsFocused()
        }
    }
})
