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

package com.davils.kiro.application.addon.navigation.theme

import androidx.compose.ui.graphics.Color
import com.davils.kiro.application.addon.navigation.config.ThemeSettings
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val NIGHT: String = "Night"

private val scheme: ColorScheme = ColorScheme(
    name = NIGHT,
    isDark = true,
    base = mapOf(BaseColor.Accent to Color(0xFFB4BEFE)),
    roles = mapOf(ColorRole.entries.first() to Color(0xFF181825)),
    terminal = mapOf(TerminalColor.Cursor to Color(0xFFF5E0DC)),
)

class ThemeSettingsTest : FunSpec({
    test("a theme leads to its text and back") {
        ThemeSettings.of(scheme).scheme(fallback = "other") shouldBe scheme
        ThemeSettings.of(scheme).colors shouldBe mapOf("accent" to "#b4befe")
    }

    test("a theme without a name is called like its file") {
        ThemeSettings(mode = ThemeSettings.Mode.Light).scheme(fallback = "meadow") shouldBe
            ColorScheme(name = "meadow", isDark = false)
    }

    test("the settings are equal by what they say") {
        val settings = ThemeSettings(name = NIGHT)
        settings shouldBe ThemeSettings(name = NIGHT)
        settings.hashCode() shouldBe ThemeSettings(name = NIGHT).hashCode()
        settings shouldNotBe ThemeSettings(name = "Day")
        "$settings" shouldBe "ThemeSettings(name=Night, mode=Dark, colors={}, roles={}, terminal={})"
    }
})
