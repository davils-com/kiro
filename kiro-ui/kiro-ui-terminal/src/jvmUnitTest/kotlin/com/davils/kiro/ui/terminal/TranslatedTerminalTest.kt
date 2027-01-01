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

package com.davils.kiro.ui.terminal

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.terminal.fixture.Heard
import com.davils.kiro.ui.terminal.fixture.SpokenTags
import com.davils.kiro.ui.terminal.fixture.Themed
import com.davils.kiro.ui.terminal.fixture.formatsOf
import com.davils.kiro.ui.terminal.fixture.themeOf
import com.davils.kiro.ui.terminal.texts.TerminalTexts
import com.davils.kiro.ui.terminal.view.TerminalView
import com.davils.kiro.ui.terminal.view.TerminalViewState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TranslatedTerminalTest : FunSpec({
    test("a draft shows only where it is allowed, and every language has a name for a terminal") {
        val label = TerminalTexts.view.label
        label.text(formatsOf("it")) shouldBe label.text(formatsOf("en"))
        val spoken = SpokenTags.map { tag -> label.text(formatsOf(tag = tag, isDraftAllowed = true)) }
        spoken.all(String::isNotBlank) shouldBe true
    }

    test("the name is the one of the language, or the one the application gives") {
        runComposeUiTest {
            setContent { Themed(themeOf("it")) { TerminalView(state = TerminalViewState(), input = Heard()) } }
            onNodeWithContentDescription("Terminale").assertExists()
        }
        runComposeUiTest {
            setContent { Themed { TerminalView(state = TerminalViewState(), input = Heard(), label = "Server") } }
            onNodeWithContentDescription("Server").assertExists()
        }
    }
})
