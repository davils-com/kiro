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

package com.davils.kiro.ui.ai.picker

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

private const val LARGE: String = "Large"
private const val SMALL: String = "Small"

private val entries: List<PickerEntry> = listOf(
    PickerEntry(key = "a", label = "Atlas", group = LARGE, terms = listOf("reasoning")),
    PickerEntry(key = "b", label = "Breeze", group = SMALL, terms = emptyList()),
    PickerEntry(key = "c", label = "Cobalt", group = LARGE, terms = emptyList()),
)

class PickerTest : FunSpec({
    context("entries") {
        test("match by name, group and terms without regard to case and match everything for a blank query") {
            val atlas = entries.first()

            atlas.matches(query = "  ") shouldBe true
            atlas.matches(query = "atl") shouldBe true
            atlas.matches(query = "LARGE") shouldBe true
            atlas.matches(query = "reason") shouldBe true
            atlas.matches(query = "breeze") shouldBe false
            atlas.toString() shouldStartWith "PickerEntry("
        }

        test("are grouped in the order of their first appearance and filtered by the query") {
            val all = groupsOf(entries = entries, query = "")
            val small = groupsOf(entries = entries, query = "bree")

            all.map { group -> group.name } shouldBe listOf(LARGE, SMALL)
            all.first().entries.map { entry -> entry.key } shouldBe listOf("a", "c")
            small.map { group -> group.name } shouldBe listOf(SMALL)
            groupsOf(entries = entries, query = "nothing") shouldBe emptyList()
            all.first().toString() shouldStartWith "PickerGroup("
        }
    }

    context("state") {
        test("moves the highlight around the ends and starts over when the query changes") {
            val state = PickerState()

            state.move(delta = -1, size = 3)
            state.highlighted shouldBe 2
            state.isMoved shouldBe true
            state.move(delta = 1, size = 3)
            state.highlighted shouldBe 0
            state.move(delta = 1, size = 0)
            state.highlighted shouldBe 0
            state.type(text = "at")
            state.query shouldBe "at"
            state.isMoved shouldBe false
        }

        test("keeps the highlight on its entry when the entries change") {
            val state = PickerState()

            state.follow(listOf("a", "b", "c"))
            state.move(delta = 1, size = 3)
            state.follow(listOf("x", "a", "b"))
            state.highlighted shouldBe 2
            state.follow(listOf("x"))
            state.highlighted shouldBe 0
            state.move(delta = 1, size = 1)
            state.type(text = "x")
            state.follow(listOf("a", "x"))
            state.highlighted shouldBe 0
            state.follow(emptyList())
            state.highlighted shouldBe 0
        }

        test("remembers that the pointer moved the highlight and forgets the query on a reset") {
            val state = PickerState()

            state.type(text = "co")
            state.point(index = 1)
            state.highlighted shouldBe 1
            state.isPointed shouldBe true
            state.isMoved shouldBe false
            state.reset()
            state.query shouldBe ""
            state.highlighted shouldBe 0
            state.isPointed shouldBe false
            state.toString() shouldStartWith "PickerState("
        }
    }
})
