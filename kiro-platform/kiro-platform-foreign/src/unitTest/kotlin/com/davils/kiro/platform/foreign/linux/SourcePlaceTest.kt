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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.linux

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import java.lang.foreign.Arena

private const val SIZE: Long = 100L
private const val PIECE: Long = 60L

class SourcePlaceTest : FunSpec({
    fun placed(block: (SourcePlace) -> Unit) {
        val bytes = NativeBytes(SIZE) { at, _, _, length -> minOf(a = length.toLong(), b = SIZE - at).toInt() }
        val place = SourcePlace(bytes)
        SourcePlace.of(bytes.handle) shouldBeSameInstanceAs place
        block(place)
        place.close()
        SourcePlace.of(bytes.handle).shouldBeNull()
        bytes.close()
    }

    fun SourcePlace.give(taking: (Long, Int) -> Boolean): Boolean =
        Arena.ofConfined().use { arena -> give(into = arena.allocate(PIECE), taking = taking) }

    test("a place moves with what is taken, until nothing is left") {
        placed { place ->
            val counts = mutableListOf<Int>()
            val places = mutableListOf<Long>()
            val given = List(3) {
                place.give { at, count ->
                    places += at
                    counts.add(count)
                }
            }
            given shouldBe listOf(true, true, false)
            places shouldBe listOf(0L, PIECE)
            counts shouldBe listOf(PIECE.toInt(), (SIZE - PIECE).toInt())
            place.position shouldBe SIZE
        }
    }

    test("a piece that is refused is given again") {
        placed { place ->
            place.give { _, _ -> false } shouldBe true
            place.position shouldBe 0L
        }
    }

    test("a jump while a piece is taken counts") {
        placed { place ->
            val isGiven = place.give { _, _ ->
                place.move(PIECE)
                true
            }
            isGiven shouldBe true
            place.position shouldBe PIECE
            place.move(1L)
            place.position shouldBe 1L
        }
    }
})
