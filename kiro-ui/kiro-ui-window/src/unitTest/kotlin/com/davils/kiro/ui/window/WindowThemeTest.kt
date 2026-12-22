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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.InputModality
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.window.splash.endDivider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PANEL: String = "panel"
private const val SIDE: Int = 20

class WindowThemeTest : FunSpec({
    test("a window inside another one tells its own keyboard from its own pointer") {
        val found = mutableListOf<InputModality?>()
        runComposeUiTest {
            setContent {
                ThemeProvider(theme = Theme.light()) {
                    found += LocalInputModality.current
                    WindowTheme(theme = Theme.light()) { found += LocalInputModality.current }
                }
            }
            waitForIdle()
        }

        found.filterNotNull().toSet().size shouldBe 2
    }

    test("the line of a splash panel is at its end, also from right to left") {
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val border = Border(width = 2.dp, color = Color.Red)
                    Box(modifier = Modifier.testTag(PANEL).size(SIDE.dp).endDivider(border))
                }
            }

            val image = onNodeWithTag(PANEL).captureToImage()
            val pixels = image.toPixelMap()
            pixels[0, SIDE / 2] shouldBe Color.Red
            pixels[SIDE - 1, SIDE / 2] shouldBe Color.Transparent
        }
    }
})
