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

package com.davils.kiro.ui.components.empty

import androidx.compose.foundation.shape.RoundedCornerShape
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EmptyTest : FunSpec({
    val light = Theme.light()
    val style = EmptyStyles.Default.resolve(light)

    context("styles") {
        test("take every length from the spacing and the icon from the medium control size") {
            style.shape shouldBe RoundedCornerShape(light.radii.xl)
            style.padding shouldBe light.spacing(steps = 6f)
            style.gap shouldBe light.spacing(steps = 4f)
            style.headerGap shouldBe light.spacing(2f)
            style.mediaBottomGap shouldBe light.spacing(2f)
            style.maxContentWidth shouldBe light.spacing(steps = 96f)
            style.iconMediaSize shouldBe light.spacing(steps = 8f)
            style.iconMediaShape shouldBe RoundedCornerShape(light.radii.lg)
            style.iconSize shouldBe light.sizes.md.icon
            style.contentGap shouldBe light.spacing(steps = 2.5f)
        }

        test("follow the unit of the spacing") {
            val wide = light.copy(spacing = light.spacing.copy(unit = light.spacing.unit * 2))

            EmptyStyles.Default.resolve(wide).padding shouldBe light.spacing(steps = 12f)
        }
    }
})
