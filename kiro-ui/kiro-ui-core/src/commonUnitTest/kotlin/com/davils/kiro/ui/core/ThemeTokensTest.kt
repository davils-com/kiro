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

package com.davils.kiro.ui.core

import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

class ThemeTokensTest : FunSpec({
    context("the sizes of a theme") {
        test("are the regular sizes unless the theme asks for another density") {
            Theme.light().sizes shouldBe ControlSizes.from()
            val compact = Theme.light().copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            compact.sizes.density shouldBe ControlDensity.Compact
            compact shouldNotBe Theme.light()
            "$compact" shouldContain "sizes=ControlSizes("
        }
    }
})
