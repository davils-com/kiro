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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private fun boundsOf(width: Double): ViewBounds = ViewBounds(left = 1.0, top = 2.0, width = width, height = 1.0)

class ViewBoundsTest : FunSpec({
    test("equal bounds are one place") {
        val bounds = boundsOf(width = 1.0)

        bounds shouldBe boundsOf(width = 1.0)
        bounds.hashCode() shouldBe boundsOf(width = 1.0).hashCode()
        bounds shouldNotBe boundsOf(width = 2.0)
        bounds.toString() shouldBe "ViewBounds(left=1.0, top=2.0, width=1.0, height=1.0)"
    }

    test("what a page says about a place ends where the page ends") {
        val room = ViewBounds(left = 0.0, top = 0.0, width = 10.0, height = 5.0)

        boundsOf(width = 2.0).within(room) shouldBe boundsOf(width = 2.0)
        boundsOf(width = 99.0).within(room) shouldBe boundsOf(width = 9.0)
        ViewBounds(left = -5.0, top = -5.0, width = 7.0, height = 99.0).within(room) shouldBe
            ViewBounds(left = 0.0, top = 0.0, width = 2.0, height = 5.0)
        ViewBounds(left = 20.0, top = 20.0, width = -1.0, height = 1.0).within(room) shouldBe
            ViewBounds(left = 10.0, top = 5.0, width = 0.0, height = 0.0)
    }
})
