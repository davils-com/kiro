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

package com.davils.kiro.ui.ai.messagebranch

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val THREE: Int = 3

class BranchCursorTest : FunSpec({
    test("steps between the versions and stops at both ends") {
        val first = BranchCursor(count = THREE, selected = 0)
        val last = BranchCursor(count = THREE, selected = 2)

        first.hasPrevious shouldBe false
        first.hasNext shouldBe true
        first.next() shouldBe 1
        first.previous() shouldBe 0
        last.hasNext shouldBe false
        last.hasPrevious shouldBe true
        last.next() shouldBe 2
        last.previous() shouldBe 1
    }

    test("clamps a version outside the range and is shown only for two or more") {
        BranchCursor(count = THREE, selected = THREE + 2).selected shouldBe 2
        BranchCursor(count = THREE, selected = -1).selected shouldBe 0
        BranchCursor(count = 0, selected = 2).selected shouldBe 0
        BranchCursor(count = 1, selected = 0).isShown shouldBe false
        BranchCursor(count = 2, selected = 0).isShown shouldBe true
    }
})
