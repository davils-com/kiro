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

package com.davils.kiro.ui.window.accessibility

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.window.accessibility.windows.internal.windowsPreferencesOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.toList
import java.awt.SystemColor

private const val BLACK: Int = 0xFF000000.toInt()

private const val WHITE: Int = 0xFFFFFFFF.toInt()

private const val LARGE: Int = 150

private const val SCALE: Float = 1.5f

private const val BROKEN: Int = 900

class SystemPreferencesTest : FunSpec({
    context("the preferences of a system") {
        test("have a source for every desktop") {
            val names = DesktopPlatform.entries.associateWith { platform -> "${SystemPreferences.sourceOf(platform)}" }

            names[DesktopPlatform.Linux] shouldBe "PortalPreferences"
            names[DesktopPlatform.MacOs] shouldBe "MacosPreferences"
            names[DesktopPlatform.Windows] shouldBe "WindowsPreferences"
            val unknown = SystemPreferences.sourceOf(DesktopPlatform.Other).watch()
            unknown.toList() shouldBe listOf(null)
            "${SystemPreferences.Current}" shouldBe names[DesktopPlatform.current()]
        }
    }

    context("the preferences of Windows") {
        test("bring the colors of a contrast theme") {
            val found = windowsPreferencesOf(isContrastHigh = true, isAnimated = false, textPercent = LARGE) { color ->
                WHITE.takeIf { color === SystemColor.windowText } ?: BLACK
            }

            found.contrast shouldBe Contrast.High
            found.isMotionReduced shouldBe true
            found.textScale shouldBe SCALE
            found.palette?.foreground shouldBe Color.White
            found.palette?.background shouldBe Color.Black
        }

        test("ask for nothing where nothing is set or can be read") {
            listOf(null, BROKEN).forEach { percent ->
                val found =
                    windowsPreferencesOf(isContrastHigh = false, isAnimated = null, textPercent = percent) { BLACK }
                found shouldBe AccessibilityPreferences()
            }
        }
    }
})
