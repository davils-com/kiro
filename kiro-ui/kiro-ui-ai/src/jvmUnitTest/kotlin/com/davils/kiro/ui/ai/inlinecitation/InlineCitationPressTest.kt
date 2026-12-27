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

package com.davils.kiro.ui.ai.inlinecitation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import com.davils.kiro.ui.ai.sources.Source
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Release notes"

@OptIn(ExperimentalTestApi::class)
class InlineCitationPressTest : FunSpec({
    test("a press opens no source that took the place of another one before the release") {
        val opened = mutableListOf<Source>()
        runComposeUiTest {
            var sources by mutableStateOf(listOf(Source(title = TITLE, address = "https://a.example")))
            setContent {
                Themed { InlineCitation(sources = sources, onSourceClick = { source -> opened += source }) }
            }

            pressAt(centerOf(onNodeWithText("a.example")))
            sources = listOf(Source(title = TITLE, address = "https://b.example"))
            release()
        }

        opened shouldBe emptyList()
    }

    test("a web address without a readable host is shown as it is, not under its title") {
        val address = "https:kotlinlang.org"
        runComposeUiTest {
            setContent {
                Themed { InlineCitation(sources = listOf(Source(title = TITLE, address = address))) }
            }

            onNodeWithText(address).assertExists()
            onNodeWithText(TITLE).assertDoesNotExist()
        }
    }

    test("a document that is no page of the web goes by its title") {
        runComposeUiTest {
            setContent {
                Themed { InlineCitation(sources = listOf(Source(title = TITLE, address = "file:///home/notes.txt"))) }
            }

            onNodeWithText(TITLE).assertExists()
        }
    }
})
