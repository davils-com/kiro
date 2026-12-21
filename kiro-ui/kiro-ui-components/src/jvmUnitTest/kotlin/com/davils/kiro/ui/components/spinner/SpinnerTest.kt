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

package com.davils.kiro.ui.components.spinner

import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlSizes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SpinnerTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take the icon size of a medium control and stand still when motion is reduced") {
            SpinnerStyles.Default.resolve(light).size shouldBe light.sizes.md.icon
            SpinnerStyles.Default.resolve(light).isAnimated shouldBe true
            SpinnerStyles.Default.resolve(reducedMotion).isAnimated shouldBe false
        }

        test("follow the control sizes of the theme") {
            val sizes = ControlSizes.from()
            val large = light.copy(sizes = sizes.copy(md = sizes.md.copy(icon = sizes.md.icon * 2)))

            SpinnerStyles.Default.resolve(large).size shouldBe light.sizes.md.icon * 2
        }
    }
})
