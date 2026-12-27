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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.menu.fixture.hold
import com.davils.kiro.ui.components.menu.fixture.press
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

private const val ALPHA: String = "alpha"
private const val BETA: String = "beta"
private const val GAMMA: String = "gamma"
private const val NEW: String = "new"
private const val REPEATS: Int = 20

@OptIn(ExperimentalTestApi::class)
private fun edited(act: ComposeUiTest.(SnapshotStateList<String>) -> Unit): List<String> {
    val tags = listOf(ALPHA, BETA, GAMMA).toMutableStateList()
    runComposeUiTest {
        setContent {
            Themed {
                TagsInput(
                    tags = tags.toList(),
                    onTagsChange = { next ->
                        tags.clear()
                        tags += next
                    },
                )
            }
        }

        onNode(hasSetTextAction()).requestFocus()
        act(tags)
        waitForIdle()
    }
    return tags.toList()
}

@OptIn(ExperimentalTestApi::class)
class TagsInputKeyTest : FunSpec({
    context("the highlighted tag") {
        test("is the one that Delete removes when another comes before it") {
            val left = edited { tags ->
                press(key = Key.DirectionLeft, times = 2)
                tags.add(index = 0, element = NEW)
                waitForIdle()
                press(Key.Delete)
            }

            left shouldContainExactly listOf(NEW, ALPHA, GAMMA)
        }

        test("is none when it goes, so Delete removes nothing") {
            val left = edited { tags ->
                press(key = Key.DirectionLeft, times = 2)
                tags.remove(BETA)
                waitForIdle()
                press(Key.Delete)
            }

            left shouldContainExactly listOf(ALPHA, GAMMA)
        }
    }

    context("a key that is held") {
        test("highlights the last tag once with Backspace") {
            edited { hold(key = Key.Backspace, repeats = REPEATS) } shouldContainExactly listOf(ALPHA, BETA, GAMMA)
        }

        test("removes one tag with Backspace") {
            val left = edited {
                press(Key.Backspace)
                hold(key = Key.Backspace, repeats = REPEATS)
            }

            left shouldContainExactly listOf(ALPHA, BETA)
        }

        test("removes one tag with Delete") {
            val left = edited {
                press(key = Key.DirectionLeft, times = 2)
                hold(key = Key.Delete, repeats = REPEATS)
            }

            left shouldContainExactly listOf(ALPHA, GAMMA)
        }

        test("clears the text with Backspace and leaves the tags") {
            val left = edited {
                onNode(hasSetTextAction()).performTextInput(NEW)
                hold(key = Key.Backspace, repeats = REPEATS)
                press(Key.Backspace)
                press(Key.Backspace)
            }

            left shouldContainExactly listOf(ALPHA, BETA)
        }
    }
})
