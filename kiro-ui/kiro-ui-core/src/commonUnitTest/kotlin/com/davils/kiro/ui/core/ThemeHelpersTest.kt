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

import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.color.darkAware
import com.davils.kiro.ui.core.typography.textStyleOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val DAY: String = "day"
private const val NIGHT: String = "night"

class ThemeHelpersTest : FunSpec({
    test("a text style takes its size, line and font from the theme") {
        val light = Theme.light()
        val size = light.typography.scale.sm
        val style = light.textStyleOf(size = size, weight = FontWeight.Medium)
        style.fontSize shouldBe size.fontSize
        style.lineHeight shouldBe size.lineHeight
        style.fontFamily shouldBe light.typography.families.sans
        style.fontWeight shouldBe FontWeight.Medium
    }

    test("a value follows the brightness of the theme") {
        Theme.light().darkAware(light = DAY, dark = NIGHT) shouldBe DAY
        Theme.dark().darkAware(light = DAY, dark = NIGHT) shouldBe NIGHT
    }

    test("a disabled control stays easier to see in high contrast") {
        val strong = Theme.highContrast(isDark = false)
        strong.disabledAlpha shouldBeGreaterThan Theme.light().disabledAlpha
    }

    test("the faint fill is quieter than the soft one") {
        val fill = Theme.light().colors.fill
        fill.faint shouldBe fill.soft.copy(alpha = 0.5f)
    }
})
