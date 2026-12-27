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

package com.davils.kiro.ui.components.table

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val WORDS: Int = 8_000

private const val BREAKS: Int = 7_000

private const val COLUMNS: Int = 24

private const val WIDE: Int = 800

private const val TALL: Int = 200_000

private const val SIDE: Int = 40

@OptIn(ExperimentalTestApi::class)
class LongTableTest : FunSpec({
    test("a cell with a very long text wraps") {
        runComposeUiTest {
            setContent { Dense { Table { row { cell { Text("word ".repeat(WORDS), Modifier.testTag(TAG)) } } } } }

            onNodeWithTag(TAG).getUnclippedBoundsInRoot().height shouldBeGreaterThan SIDE.dp
        }
    }

    test("a row as tall as thousands of lines shows and can be pressed over its whole height") {
        runComposeUiTest {
            setContent {
                Dense {
                    Table {
                        row(onClick = {}) { cell { Text("line\n".repeat(BREAKS), Modifier.testTag(TAG)) } }
                    }
                }
            }

            rowHeight() shouldBeGreaterThan onNodeWithTag(TAG).getUnclippedBoundsInRoot().height
        }
    }

    test("a wide table with a tall row fills the row") {
        runComposeUiTest {
            setContent {
                Dense {
                    Table {
                        row(onClick = {}) {
                            repeat(COLUMNS) { cell { Box(modifier = Modifier.width(WIDE.dp)) } }
                            cell { Text("line\n".repeat(BREAKS), Modifier.testTag(TAG)) }
                        }
                    }
                }
            }

            rowHeight() shouldBeGreaterThan onNodeWithTag(TAG).getUnclippedBoundsInRoot().height
        }
    }

    test("a row follows its content when that grows beyond a measurement and shrinks again") {
        var tall by mutableStateOf(1)
        runComposeUiTest {
            setContent {
                Dense {
                    Table { row(onClick = {}) { cell { Tall(parts = tall) } } }
                }
            }
            val short = rowHeight()
            tall = 2
            waitForIdle()
            rowHeight() shouldBe short + TALL.dp / 2
            tall = 1
            waitForIdle()
            rowHeight() shouldBe short
        }
    }
})

@Composable
private fun Tall(parts: Int) {
    Column {
        repeat(parts) { Box(modifier = Modifier.size(width = SIDE.dp, height = TALL.dp / 2)) }
    }
}

@Composable
private fun Dense(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides Density(2f)) { Themed(content = content) }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.rowHeight(): Dp = onNode(hasClickAction()).getUnclippedBoundsInRoot().height
