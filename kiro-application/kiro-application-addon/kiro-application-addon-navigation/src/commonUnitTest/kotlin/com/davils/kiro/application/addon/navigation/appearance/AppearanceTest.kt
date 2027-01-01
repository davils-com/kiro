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

package com.davils.kiro.application.addon.navigation.appearance

import androidx.compose.ui.graphics.Color
import com.davils.kiro.application.addon.navigation.ui.internal.themeOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.SystemPalette
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SMALL: Float = 0.5f

private val palette: SystemPalette = SystemPalette(
    background = Color.Black,
    foreground = Color.White,
    control = Color.Black,
    controlForeground = Color.White,
    highlight = Color.Yellow,
    highlightForeground = Color.Black,
    disabledForeground = Color.Gray,
)

private val asked: AccessibilityPreferences =
    AccessibilityPreferences(contrast = Contrast.High, isMotionReduced = true, textScale = 2f, palette = palette)

class AppearanceTest : FunSpec({
    context("an appearance over the preferences of the system") {
        test("follows them by default") {
            Appearance().over(asked) shouldBe asked
            Appearance().over(AccessibilityPreferences()) shouldBe AccessibilityPreferences()
        }

        test("wins where it says something itself") {
            val plain = Appearance(contrast = ContrastMode.Standard, motion = MotionMode.Full)
            plain.over(asked) shouldBe AccessibilityPreferences(textScale = 2f)
            val strong = Appearance(contrast = ContrastMode.High, motion = MotionMode.Reduced)
            strong.over(AccessibilityPreferences()) shouldBe
                AccessibilityPreferences(contrast = Contrast.High, isMotionReduced = true)
        }

        test("keeps the texts within what can be read") {
            Appearance(textScale = 2f).over(asked).textScale shouldBe Appearance.TEXT_SCALES.endInclusive
            Appearance(textScale = SMALL).over(AccessibilityPreferences(textScale = SMALL)).textScale shouldBe SMALL
        }

        test("scales the interface on its own and keeps it within what can be used") {
            val scaled = Appearance(interfaceScale = 2f).over(AccessibilityPreferences(textScale = 2f))
            scaled shouldBe AccessibilityPreferences(textScale = 2f, interfaceScale = 2f)
            val largest = Appearance(interfaceScale = 2f).over(AccessibilityPreferences(interfaceScale = 2f))
            largest.interfaceScale shouldBe Appearance.INTERFACE_SCALES.endInclusive
            shouldThrow<IllegalArgumentException> { Appearance(interfaceScale = 4f) }
        }

        test("is equal by what it says") {
            val appearance = Appearance(mode = ColorMode.Dark, contrast = ContrastMode.High)
            appearance shouldBe Appearance().copy(mode = ColorMode.Dark, contrast = ContrastMode.High)
            appearance.hashCode() shouldBe Appearance(ColorMode.Dark, contrast = ContrastMode.High).hashCode()
            "$appearance" shouldBe
                "Appearance(mode=Dark, textScale=1.0, interfaceScale=1.0, contrast=High, motion=System, " +
                "lightTheme=none, darkTheme=none, areOwnThemesAllowed=true)"
            val enforced = AppearanceEnforcement(isMotionEnforced = true)
            enforced shouldNotBe AppearanceEnforcement()
            enforced.hashCode() shouldBe AppearanceEnforcement(isMotionEnforced = true).hashCode()
            "$enforced" shouldBe "AppearanceEnforcement(isModeEnforced=false, isTextScaleEnforced=false, " +
                "isInterfaceScaleEnforced=false, isContrastEnforced=false, isMotionEnforced=true, " +
                "isLightThemeEnforced=false, isDarkThemeEnforced=false)"
        }
    }

    context("the theme of Kiro") {
        test("takes the colors of the person, a strong contrast or its own colors") {
            themeOf(isDark = false, preferences = asked).colors.accent.solid shouldBe Color.Yellow
            val strong = AccessibilityPreferences(contrast = Contrast.High)
            themeOf(isDark = true, preferences = strong) shouldBe Theme.highContrast(isDark = true)
            themeOf(isDark = true, preferences = AccessibilityPreferences()) shouldBe Theme.dark()
            themeOf(isDark = false, preferences = AccessibilityPreferences()) shouldBe Theme.light()
        }

        test("takes the colors of a chosen theme unless the person asks for a strong contrast") {
            val scheme = ColorScheme(name = "Meadow", isDark = true, base = mapOf(BaseColor.Accent to Color.Green))
            val plain = AccessibilityPreferences()
            themeOf(isDark = true, preferences = plain, scheme = scheme).colors.accent.solid shouldBe Color.Green
            val strong = AccessibilityPreferences(contrast = Contrast.High)
            val shown = themeOf(isDark = true, preferences = strong, scheme = scheme)
            shown shouldBe Theme.highContrast(isDark = true)
        }

        test("is named for each of the two appearances") {
            val appearance = Appearance(lightTheme = "day", darkTheme = "night")
            appearance.theme(isDark = false) shouldBe "day"
            appearance.theme(isDark = true) shouldBe "night"
            Appearance().theme(isDark = true) shouldBe null
        }
    }
})
