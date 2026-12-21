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

package com.davils.kiro.ui.core.style

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.observed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val accentKey: StyleKey<Color> = StyleKey(name = "accent") { theme -> theme.colors.fill.hover }

class CurrentStyleTest : FunSpec({
    context("current") {
        test("is the default of the key for the theme of the composition") {
            val style = observed(initial = Color.Unspecified) { observe ->
                ThemeProvider(theme = Theme.dark()) { observe(accentKey.current) }
            }

            val dark = Theme.dark()

            style shouldBe dark.colors.fill.hover
        }

        test("follows the overrides of the theme") {
            val theme = Theme.light().copy(components = ComponentStyles.Default.with(accentKey) { _, _ -> Color.Red })
            val style = observed(initial = Color.Unspecified) { observe ->
                ThemeProvider(theme = theme) { observe(accentKey.current) }
            }

            style shouldBe Color.Red
        }
    }
})
