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
private const val BELOW_START: Float = 120f
private const val SECOND: Float = 300f
private const val THIRD: Float = 700f

class SectionOutlineTest : FunSpec({
    val outline = SectionOutline(tops = mapOf(USAGE to THIRD, INTRO to 0f, SETUP to SECOND))

    test("takes the last section the page has scrolled to, whatever the order they were registered in") {
        outline.activeAt(offset = 0f) shouldBe INTRO
        outline.activeAt(offset = 299.5f) shouldBe SETUP
        outline.activeAt(offset = 450f) shouldBe SETUP
        outline.activeAt(offset = 5_000f) shouldBe USAGE
    }

    test("takes the first section above its start") {
        SectionOutline(tops = mapOf(INTRO to BELOW_START, SETUP to SECOND)).activeAt(offset = 0f) shouldBe INTRO
    }

    test("has no section without one") {
        SectionOutline(tops = emptyMap<String, Float>()).activeAt(offset = 0f) shouldBe null
    }
})
