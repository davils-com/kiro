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

package com.davils.kiro.ui.core.layout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val LARGEST: Int = 262_142

private const val HALF: Int = 200_000

private const val WIDEST_TEXT: Int = 32_766

private const val LETTERS: Int = 60_000

private const val PADDING: Int = 8

private const val NARROW: Int = 40

private const val WIDE: Int = 100

private const val LETTER: String = "m"

@OptIn(ExperimentalTestApi::class)
class NaturalSizesTest : FunSpec({
    test("a column is as wide as its widest child") {
        measured { report ->
            Column(modifier = Modifier.wrapContentSize(unbounded = true).naturalWidth().onSizeChanged(report)) {
                Spacer(modifier = Modifier.size(width = WIDE.dp, height = NARROW.dp))
                Spacer(modifier = Modifier.fillMaxWidth().height(NARROW.dp))
            }
        } shouldBe IntSize(width = WIDE, height = NARROW * 2)
    }

    test("a row is as tall as its tallest child") {
        measured { report ->
            Row(modifier = Modifier.naturalHeight(IntrinsicSize.Min).onSizeChanged(report)) {
                Spacer(modifier = Modifier.size(width = NARROW.dp, height = WIDE.dp))
                Spacer(modifier = Modifier.fillMaxHeight().width(NARROW.dp))
            }
        } shouldBe IntSize(width = NARROW * 2, height = WIDE)
    }

    test("a fixed side stays as it is and a changed size takes effect") {
        var size by mutableStateOf(IntrinsicSize.Min)
        val widths = mutableListOf<Int>()
        runComposeUiTest {
            setContent {
                Column(modifier = Modifier.naturalWidth(size).onSizeChanged { measured -> widths += measured.width }) {
                    BasicText(text = "$LETTER $LETTER", modifier = Modifier.boundedNaturalSize())
                }
            }
            waitForIdle()
            size = IntrinsicSize.Max
            waitForIdle()
        }
        widths.last() shouldBeGreaterThan widths.first()
        measured { report ->
            Column(modifier = Modifier.width(WIDE.dp).naturalWidth().onSizeChanged(report)) {
                Spacer(modifier = Modifier.size(NARROW.dp))
            }
        } shouldBe IntSize(width = WIDE, height = NARROW)
    }

    test("a long text in a row in a column wraps at the widest natural width of a text") {
        measured { report ->
            Column(modifier = Modifier.wrapContentSize(unbounded = true).naturalWidth().onSizeChanged(report)) {
                Row(modifier = Modifier.padding(horizontal = PADDING.dp)) {
                    BasicText(text = LETTER.repeat(LETTERS), modifier = Modifier.boundedNaturalSize())
                }
            }
        }.width shouldBe WIDEST_TEXT + PADDING * 2
    }

    test("a content that is wider than a measurement gets the largest width") {
        measured { report ->
            Row(modifier = Modifier.wrapContentSize(unbounded = true).naturalWidth().onSizeChanged(report)) {
                repeat(times = 2) { Spacer(modifier = Modifier.size(width = HALF.dp, height = NARROW.dp)) }
            }
        }.width shouldBe LARGEST
    }
})

@OptIn(ExperimentalTestApi::class)
private fun measured(content: @Composable (report: (IntSize) -> Unit) -> Unit): IntSize {
    val sizes = mutableListOf<IntSize>()
    runComposeUiTest {
        setContent { content { size -> sizes += size } }
        waitForIdle()
    }
    return sizes.last()
}
