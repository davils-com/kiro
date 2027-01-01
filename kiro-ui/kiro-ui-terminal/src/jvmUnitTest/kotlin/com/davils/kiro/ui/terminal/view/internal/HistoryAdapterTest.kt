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

package com.davils.kiro.ui.terminal.view.internal

import com.davils.kiro.ui.terminal.fixture.Heard
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalViewState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HEIGHT: Int = 10

private const val FIRST: Long = 50

private const val BOTTOM: Long = 150

private const val OFFSET: Double = 500.0

private const val CONTENT: Double = 1040.0

private const val VIEWPORT: Double = 40.0

private val PLACES = listOf(0.0, 104.0, 99_999.0, -5.0)

private val SCREEN = TerminalScreen(
    columns = 80,
    lines = List(4) { ScreenLine.Empty },
    top = 100,
    first = FIRST,
    bottom = BOTTOM,
)

class HistoryAdapterTest : FunSpec({
    test("the bar counts from the first line that is still there") {
        val adapter = HistoryAdapter(state = TerminalViewState(SCREEN), input = Heard(), lineHeight = HEIGHT)
        adapter.scrollOffset shouldBe OFFSET
        adapter.contentSize shouldBe CONTENT
        adapter.viewportSize shouldBe VIEWPORT
    }

    test("it asks for a line and never for one that is not there") {
        val heard = Heard()
        val adapter = HistoryAdapter(state = TerminalViewState(SCREEN), input = heard, lineHeight = HEIGHT)
        PLACES.forEach { offset -> adapter.scrollTo(offset) }
        heard.tops shouldBe listOf(FIRST, FIRST + HEIGHT, BOTTOM, FIRST)
    }
})
