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

package com.davils.kiro.application.addon.navigation.input

import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.ServerShortcut
import com.davils.kiro.application.addon.navigation.bench.benched
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.input.internal.isApplePlatform
import com.davils.kiro.application.addon.navigation.menu.KeyModifier
import com.davils.kiro.application.addon.navigation.menu.shortcut
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class NavigationKeysTest : FunSpec({
    context("the text of a shortcut") {
        test("follows the platform") {
            textOf(ServerShortcut, isApple = false) shouldBe "Ctrl+Shift+S"
            shortcutText(ServerShortcut) shouldBe textOf(ServerShortcut, isApple = isApplePlatform())
            textOf(ServerShortcut, isApple = true) shouldBe "\u21E7\u2318S"
            textOf(shortcut("F2", KeyModifier.Control, KeyModifier.Alt, KeyModifier.Meta), isApple = false) shouldBe
                "Ctrl+Alt+Meta+F2"
            textOf(shortcut("Enter"), isApple = true) shouldBe "Enter"
        }

        test("maps the primary modifier to Command on Apple platforms and to Control elsewhere") {
            physicalOf(setOf(KeyModifier.Primary, KeyModifier.Shift), isApple = true) shouldBe setOf(
                KeyModifier.Meta,
                KeyModifier.Shift,
            )
            physicalOf(setOf(KeyModifier.Primary), isApple = false) shouldBe setOf(KeyModifier.Control)
        }
    }

    context("the navigation keys") {
        test("keep their menus") {
            benched(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Secondary))
                val keys = NavigationKeys(
                    pages = bench.pages,
                    menus = listOf(menu),
                    scope = bench.scope,
                )
                keys.menus shouldBe listOf(menu)
                keys.pages shouldBe bench.pages
                keys.toString() shouldBe "NavigationKeys(menus=1)"
            }
        }
    }
})
