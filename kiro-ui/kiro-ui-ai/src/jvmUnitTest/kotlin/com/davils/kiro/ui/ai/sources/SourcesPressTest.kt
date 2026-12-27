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

package com.davils.kiro.ui.ai.sources

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.centerOf
import com.davils.kiro.ui.ai.fixture.clickAt
import com.davils.kiro.ui.ai.fixture.pressAt
import com.davils.kiro.ui.ai.fixture.release
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val GUIDE: String = "Guide"

private val guide: Source = Source(title = GUIDE, address = "https://kotlinlang.org/docs")
private val news: Source = Source(title = "News", address = "https://blog.jetbrains.com")

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(sources: List<Source>, opened: MutableList<Source>) {
    setContent {
        Themed {
            Sources(
                sources = sources,
                expanded = true,
                onExpandedChange = {},
                onSourceClick = { source -> opened += source },
            )
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class SourcesPressTest : FunSpec({
    fun sources(): SnapshotStateList<Source> = mutableStateListOf(guide)

    test("a press opens no source that was put in front before the release") {
        val sources = sources()
        val opened = mutableListOf<Source>()
        runComposeUiTest {
            show(sources = sources, opened = opened)
            pressAt(centerOf(onNodeWithText(GUIDE)))
            sources.add(index = 0, element = news)
            release()
        }

        opened.contains(news) shouldBe false
    }

    test("the focus stays with its source when another one is put in front") {
        val sources = sources()
        val opened = mutableListOf<Source>()
        runComposeUiTest {
            show(sources = sources, opened = opened)
            onNode(hasClickAction() and hasText(GUIDE)).requestFocus()
            sources.add(index = 0, element = news)
            waitForIdle()
            onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }

        opened shouldBe listOf(guide)
    }

    test("the same source may be listed twice") {
        val opened = mutableListOf<Source>()
        runComposeUiTest {
            show(sources = listOf(guide, news, guide), opened = opened)
            clickAt(centerOf(onNodeWithText("News")))
        }

        opened shouldBe listOf(news)
    }

    test("a line break in an address hides nothing behind it") {
        runComposeUiTest {
            val source = Source(title = GUIDE, address = "https://kotlinlang.org\n.evil.example/a")
            show(sources = listOf(source), opened = mutableListOf())

            onNodeWithText("https://kotlinlang.org.evil.example/a", substring = true).assertIsDisplayed()
        }
    }
})
