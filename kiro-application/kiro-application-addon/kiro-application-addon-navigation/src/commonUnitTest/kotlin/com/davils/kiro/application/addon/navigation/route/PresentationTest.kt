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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.minutes

class PresentationTest : FunSpec({
    context("presentations") {
        test("name themselves") {
            Presentation.Page.toString() shouldBe "Page"
            Presentation.Dialog.toString() shouldBe "Dialog"
            SheetSide.entries.forEach { side -> Presentation.Sheet(side).toString() shouldBe "Sheet($side)" }
        }

        test("compare sheets by their side") {
            Presentation.Sheet(SheetSide.End) shouldBe Presentation.Sheet(SheetSide.End)
            Presentation.Sheet(SheetSide.End).hashCode() shouldBe SheetSide.End.hashCode()
            Presentation.Sheet(SheetSide.End) shouldNotBe Presentation.Sheet(SheetSide.Start)
            Presentation.Sheet(SheetSide.Top) as Any shouldNotBe Presentation.Dialog
        }
    }

    context("values compared with another type") {
        test("are never equal to it") {
            val root = checkNotNull(RouteLink.parse("/").getOrNull())
            listOf<Any>(PathTemplate.ROOT, Presentation.Sheet(SheetSide.Bottom), root).forEach { value ->
                value.equals(value.toString()) shouldBe false
            }
        }
    }

    context("limits") {
        test("bound every timeout") {
            Limits.MAX_TIMEOUT shouldBe 10.minutes
        }
    }
})
