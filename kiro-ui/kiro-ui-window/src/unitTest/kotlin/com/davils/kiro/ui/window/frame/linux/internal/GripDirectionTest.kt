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

package com.davils.kiro.ui.window.frame.linux.internal

import com.davils.kiro.ui.window.frame.ResizeEdge
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val UPPER_LEFT: Long = 0L

private const val RIGHT: Long = 3L

private const val LOWER_RIGHT: Long = 4L

private const val LEFT: Long = 7L

private const val MOVE: Long = 8L

class GripDirectionTest : FunSpec({
    test("the directions go around the window from the upper left corner as the window manager counts them") {
        directionOf(ResizeEdge.NorthWest) shouldBe UPPER_LEFT
        directionOf(ResizeEdge.East) shouldBe RIGHT
        directionOf(ResizeEdge.SouthEast) shouldBe LOWER_RIGHT
        directionOf(ResizeEdge.West) shouldBe LEFT
        ResizeEdge.entries.distinctBy(::directionOf) shouldBe ResizeEdge.entries
    }

    test("a move comes after the directions of the edges") {
        moving shouldBe MOVE
    }
})
