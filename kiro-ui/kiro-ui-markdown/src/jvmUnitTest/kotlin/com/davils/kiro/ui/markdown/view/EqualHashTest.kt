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

package com.davils.kiro.ui.markdown.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.fixture.Themed
import com.davils.kiro.ui.markdown.fixture.equalHashes
import com.davils.kiro.ui.markdown.fixture.otherHashes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.comparables.shouldBeLessThan
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val WARM: Int = 256
private const val FACTOR: Int = 10

private fun timeToShow(text: String): Duration {
    val state = MarkdownState().apply { update(text) }
    var time = Duration.ZERO
    runComposeUiTest {
        time = measureTime {
            setContent { Themed { Box(Modifier.size(300.dp)) { LazyMarkdown(state) } } }
            waitForIdle()
        }
    }
    return time
}

private fun check(separator: String, prefix: String) {
    val texts = listOf(otherHashes, equalHashes).map { words ->
        words.joinToString(separator) { word -> prefix + word }
    }
    texts.forEach { text -> timeToShow(text.take(WARM * prefix.length + WARM)) }
    val [other, equal] = texts.map(::timeToShow)

    equal shouldBeLessThan other * FACTOR + 1.seconds
}

class EqualHashTest : FunSpec({
    test("the words of the samples have one hash code or many") {
        equalHashes.map(String::hashCode).distinct() shouldHaveSize 1
        otherHashes.distinct() shouldHaveSize equalHashes.size
    }

    test("a paragraph of lines with one hash code is shown as fast as another") {
        check(separator = "\n", prefix = "")
    }

    test("headings with one hash code are shown as fast as others") {
        check(separator = "\n", prefix = "# ")
    }
})
