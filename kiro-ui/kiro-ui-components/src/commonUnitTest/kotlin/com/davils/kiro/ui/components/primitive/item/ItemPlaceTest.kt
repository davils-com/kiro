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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: String = "Pump 1"
private const val SECOND: String = "Pump 2"
private const val THIRD: String = "Pump 3"

class ItemPlaceTest : FunSpec({
    context("the keys of a list") {
        test("tell equal items apart by their occurrence") {
            itemKeysOf(listOf(FIRST, null, FIRST)) shouldBe
                listOf(ItemKey(FIRST, occurrence = 0), ItemKey(null, occurrence = 0), ItemKey(FIRST, occurrence = 1))
        }
    }

    context("a place in a list") {
        test("follows its item and is empty once the item is gone") {
            val place = ItemPlace()
            place.bind(itemKeysOf(listOf(FIRST, SECOND)))
            place.index = 1

            place.bind(itemKeysOf(listOf(THIRD, FIRST, SECOND)))
            place.index shouldBe 2
            place.bind(itemKeysOf(listOf(SECOND)))
            place.index shouldBe 0
            place.bind(itemKeysOf(listOf(FIRST)))
            place.index shouldBe null
            place.bind(itemKeysOf(listOf(FIRST, SECOND)))
            place.index shouldBe null
        }

        test("is empty while its item may not be kept and for an index outside the list") {
            val place = ItemPlace()
            place.bind(itemKeysOf(listOf(FIRST, SECOND)))
            place.index = 1
            place.bind(keys = itemKeysOf(listOf(FIRST, SECOND)), isKept = { index -> index == 0 })
            place.index shouldBe null
            place.index = 2
            place.index shouldBe null
        }

        test("is only given back by the item that has it") {
            val place = ItemPlace()
            place.bind(itemKeysOf(listOf(FIRST, SECOND)))

            place.take(index = 1, isTaken = true)
            place.take(index = 0, isTaken = false)
            place.index shouldBe 1
            place.take(index = 1, isTaken = false)
            place.index shouldBe null
        }
    }

    context("the item under a resting pointer") {
        test("stays the hovered one until the pointer moves") {
            val hover = HoverPlace()
            hover.bind(itemKeysOf(listOf(FIRST, SECOND)))
            hover.track(Offset.Zero)
            hover.point(index = 0, isOver = true)
            hover.index shouldBe 0

            hover.bind(itemKeysOf(listOf(THIRD, FIRST, SECOND)))
            hover.index shouldBe 1
            hover.point(index = 1, isOver = false)
            hover.point(index = 0, isOver = true)
            hover.index shouldBe 1
            hover.track(Offset(x = 1f, y = 0f))
            hover.index shouldBe 0
        }
    }

    context("a press of a key") {
        test("is new once and belongs to the item it began on") {
            val press = KeyPress()
            val item = ItemKey(FIRST, occurrence = 0)

            press.press(key = Key.Enter, target = item) shouldBe true
            press.press(key = Key.Enter, target = ItemKey(SECOND, occurrence = 0)) shouldBe false
            press.release(Key.Spacebar) shouldBe null
            press.release(Key.Enter) shouldBe item
            press.release(Key.Enter) shouldBe null
        }

        test("ends when the focus leaves") {
            val press = KeyPress()
            press.follow(isFocused = true)
            val _ = press.press(key = Key.Enter, target = ItemKey(FIRST, occurrence = 0))

            press.follow(isFocused = false)

            press.release(Key.Enter) shouldBe null
        }
    }
})
