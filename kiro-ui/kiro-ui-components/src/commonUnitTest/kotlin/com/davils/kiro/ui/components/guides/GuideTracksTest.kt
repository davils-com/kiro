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

package com.davils.kiro.ui.components.guides

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LENGTH: Float = 100f
private const val GAP: Float = 10f
private const val MARGIN: Float = 5f
private const val COLUMNS: Int = 3

private fun shown(values: List<Float>): String = values.joinToString(separator = " ")

class GuideTracksTest : FunSpec({
    test("shares the length between its tracks and draws a line at both edges of each") {
        val tracks = GuideTracks(length = LENGTH, count = 2, gap = GAP, margin = 0f)

        shown(tracks.lines) shouldBe "0.0 45.0 55.0 100.0"
        tracks.gutters.joinToString { gutter -> "${gutter.start}-${gutter.endInclusive}" } shouldBe "45.0-55.0"
    }

    test("keeps the margin free and draws one line where two tracks touch") {
        val tracks = GuideTracks(length = LENGTH, count = COLUMNS, gap = 0f, margin = MARGIN)

        shown(tracks.lines) shouldBe "5.0 35.0 65.0 95.0"
        tracks.gutters shouldBe emptyList()
    }

    test("draws nothing without tracks") {
        val none = GuideTracks(length = LENGTH, count = 0, gap = GAP, margin = MARGIN)

        none.lines shouldBe emptyList()
        none.gutters shouldBe emptyList()
        GuideTracks(length = LENGTH, count = 1, gap = GAP, margin = 0f).gutters shouldBe emptyList()
    }
})
