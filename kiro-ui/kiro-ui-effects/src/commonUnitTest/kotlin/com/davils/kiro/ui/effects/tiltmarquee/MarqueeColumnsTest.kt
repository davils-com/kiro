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

package com.davils.kiro.ui.effects.tiltmarquee

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val COLUMNS: Int = 3
private const val COUNT: Int = 7

class MarqueeColumnsTest : FunSpec({
    test("the tiles are given out to the columns in turn") {
        val given = (0 until COLUMNS).map { column -> tilesOf(column = column, columns = COLUMNS, count = COUNT) }
        val written = given.joinToString(separator = " | ") { tiles -> tiles.joinToString(separator = " ") }
        written shouldBe "0 3 6 | 1 4 | 2 5"
    }

    test("a column outside the plane and a plane without columns get no tiles") {
        tilesOf(column = COLUMNS, columns = COLUMNS, count = COUNT) shouldBe emptyList()
        tilesOf(column = -1, columns = COLUMNS, count = COUNT) shouldBe emptyList()
        tilesOf(column = 0, columns = 0, count = COUNT) shouldBe emptyList()
    }
})
