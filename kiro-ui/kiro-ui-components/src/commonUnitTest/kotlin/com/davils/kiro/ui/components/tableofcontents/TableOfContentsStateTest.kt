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

package com.davils.kiro.ui.components.tableofcontents

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INTRO: String = "intro"
private const val SETUP: String = "setup"
private const val USAGE: String = "usage"
private const val SECOND: Float = 300f
private const val THIRD: Float = 700f
private const val MIDDLE: Float = 350f
private const val END: Float = 400f

private fun placed(scroll: TableOfContentsScroll): TableOfContentsState<String> {
    val state = TableOfContentsState<String>(scroll = scroll)
    state.place(key = INTRO, top = 0f)
    state.place(key = SETUP, top = SECOND)
    state.place(key = USAGE, top = THIRD)
    return state
}

class TableOfContentsStateTest : FunSpec({
    test("is the section it is told while it has no scroll") {
        val state = TableOfContentsState(initialActive = INTRO)

        state.active shouldBe INTRO
        state.activate(key = SETUP)
        state.active shouldBe SETUP
        state.jumpTo(key = USAGE)
        state.active shouldBe USAGE
    }

    test("is the section it is told while no section has registered its start") {
        val state = TableOfContentsState<String>(scroll = ScrollMock())

        state.active shouldBe null
        state.activate(key = SETUP)
        state.active shouldBe SETUP
    }

    test("follows the page from one section to the next") {
        val scroll = ScrollMock()
        val state = placed(scroll)

        state.active shouldBe INTRO
        scroll.offset = MIDDLE
        state.active shouldBe SETUP
        scroll.offset = THIRD
        state.active shouldBe USAGE
    }

    test("jumps to the start of a section") {
        val scroll = ScrollMock()
        val state = placed(scroll)

        state.jumpTo(key = SETUP)

        scroll.jumps shouldBe listOf(SECOND)
        state.active shouldBe SETUP
    }

    test("keeps the section it jumped to in view until the page is scrolled again") {
        val scroll = ScrollMock(limit = END)
        val state = placed(scroll)

        state.jumpTo(key = USAGE)

        scroll.offset shouldBe END
        state.active shouldBe USAGE
        scroll.offset = MIDDLE
        state.active shouldBe SETUP
        scroll.offset = END
        state.active shouldBe USAGE
        state.activate(key = INTRO)
        state.active shouldBe SETUP
    }

    test("does not scroll to a section it does not know") {
        val scroll = ScrollMock()
        val state = placed(scroll)

        state.jumpTo(key = "appendix")

        scroll.jumps shouldBe emptyList()
        state.active shouldBe INTRO
    }

    test("forgets a section that left the page") {
        val scroll = ScrollMock()
        val state = placed(scroll)
        scroll.offset = THIRD

        state.remove(key = USAGE)

        state.active shouldBe SETUP
        "$state" shouldBe "TableOfContentsState(sections=2)"
    }
})
