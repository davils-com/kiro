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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LETTERS: Int = 1_000_000

private const val ROW: Int = 10_000

private const val LINES: Int = 20_000

private const val ROW_LIMIT: Int = 1_000

private const val WIDTH: Int = 200

private const val EDGE: Int = 4

private const val LETTER: String = "m"

private const val LINE: String = "y"

private const val SHOWN_LATER: Int = 4

private const val DENSE: Float = 4f

private val densities = listOf(1f, 2f, DENSE)

@OptIn(ExperimentalTestApi::class)
class LongCodeTest : FunSpec({
    densities.forEach { density ->
        listOf(true, false).forEach { isWrapped ->
            test("shows a line of a million letters at density $density, wrapped $isWrapped") {
                runComposeUiTest {
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(density)) {
                            Subject(code = LETTER.repeat(LETTERS), isWrapped = isWrapped)
                        }
                    }

                    onAllNodesWithText(LETTER.repeat(ROW)).assertCountEquals(LETTERS / ROW)
                }
            }
        }
    }

    test("numbers a long line once") {
        runComposeUiTest {
            setContent { Subject(code = LETTER.repeat(ROW + 1) + "\n$LINE", isLineNumbered = true) }

            onAllNodesWithText("1").assertCountEquals(1)
            onNodeWithText("2").assertExists()
        }
    }

    test("shows the first rows of a long code and more of them on request") {
        runComposeUiTest {
            setContent { Subject(code = "$LINE\n".repeat(LINES), rowLimit = 2) }

            onAllNodesWithText(LINE).assertCountEquals(2)
            onNodeWithText("Show more lines, 19,998 hidden").performClick()
            waitForIdle()
            onAllNodesWithText(LINE).assertCountEquals(SHOWN_LATER)
            onNodeWithText("Show more lines, 19,996 hidden").assertExists()
        }
    }

    test("builds only the rows it shows by default") {
        runComposeUiTest {
            setContent { Subject(code = "$LINE\n".repeat(LINES)) }

            onAllNodesWithText(LINE).assertCountEquals(ROW_LIMIT)
        }
    }

    listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { direction ->
        test("fills the whole width behind a short highlighted line in $direction") {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        Subject(code = LINE, lineVariants = mapOf(1 to CodeLineVariant.Highlighted))
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val block = image.toPixelMap()
                block[EDGE, block.height / 2] shouldBe Color.Magenta
                block[block.width - EDGE, block.height / 2] shouldBe Color.Magenta
            }
        }
    }
})

@Composable
private fun Subject(
    code: String,
    isWrapped: Boolean = false,
    isLineNumbered: Boolean = false,
    rowLimit: Int = ROW_LIMIT,
    lineVariants: Map<Int, CodeLineVariant> = emptyMap(),
) {
    Themed {
        val style = codeBlockStyle(variant = CodeBlockVariant.Default, size = CodeBlockSize.Default)
        CodeBlock(
            modifier = Modifier.width(WIDTH.dp).testTag(TAG),
            style = style.copy(rowLimit = rowLimit, highlighted = Color.Magenta),
        ) {
            CodeBlockContent(
                code = code,
                isWrapped = isWrapped,
                isLineNumbered = isLineNumbered,
                lineVariants = lineVariants,
            )
        }
    }
}
