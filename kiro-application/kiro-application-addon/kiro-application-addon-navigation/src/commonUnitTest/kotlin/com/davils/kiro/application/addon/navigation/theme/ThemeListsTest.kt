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

import com.davils.kiro.application.addon.navigation.theme.internal.ThemeIds
import com.davils.kiro.application.addon.navigation.theme.internal.ThemeLists
import com.davils.kiro.ui.core.scheme.ColorScheme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ID: String = "meadow"

private const val KIRO_DARK: String = "kiro-dark"

private const val ID_LENGTH: Int = 48

private fun entry(
    id: String = ID,
    origin: ThemeOrigin = ThemeOrigin.User,
    name: String = id,
    isDark: Boolean = true,
): ThemeEntry = ThemeEntry(id = id, scheme = ColorScheme(name = name, isDark = isDark), origin = origin)

class ThemeListsTest : FunSpec({
    context("the themes somebody can choose") {
        test("begin with those of Kiro and go on by their names") {
            val added = entry(id = "zebra", origin = ThemeOrigin.Application, name = "anthill")
            val kept = listOf(entry(id = "b", name = "Zoo"), entry(id = "a", name = "bear"))
            val merged = ThemeLists.merged(given = listOf(added), kept = kept, areOwnAllowed = true)
            merged.map(ThemeEntry::id) shouldBe listOf("kiro-light", KIRO_DARK, "zebra", "a", "b")
        }

        test("keep the one of the administrator when two have one id") {
            val kept = listOf(entry(origin = ThemeOrigin.Policy), entry())
            val given = listOf(entry(origin = ThemeOrigin.Application))
            val merged = ThemeLists.merged(given = given, kept = kept, areOwnAllowed = true)
            merged.last() shouldBe entry(origin = ThemeOrigin.Policy)
            merged.size shouldBe ThemeLists.own.size + 1
        }

        test("leave out those of the user where they are forbidden, and never replace those of Kiro") {
            val kept = listOf(entry(), entry(id = "studio", origin = ThemeOrigin.System), entry(id = KIRO_DARK))
            val allowed = ThemeLists.merged(given = emptyList(), kept = kept, areOwnAllowed = false)
            allowed.map(ThemeEntry::id) shouldBe listOf("kiro-light", KIRO_DARK, "studio")
            val all = ThemeLists.merged(given = emptyList(), kept = kept, areOwnAllowed = true)
            all.first { theme -> theme.id == KIRO_DARK }.origin shouldBe ThemeOrigin.Kiro
        }

        test("give their colors for the appearance they are made for alone") {
            val themes = listOf(entry())
            ThemeLists.schemeOf(themes = themes, id = ID, isDark = true) shouldBe entry().scheme
            ThemeLists.schemeOf(themes = themes, id = ID, isDark = false) shouldBe null
            ThemeLists.schemeOf(themes = themes, id = "gone", isDark = true) shouldBe null
            ThemeLists.schemeOf(themes = themes, id = null, isDark = true) shouldBe null
        }
    }

    context("an id") {
        test("resembles the name and is free") {
            ThemeIds.free(name = "Catppuccin Mocha Lavender", taken = emptySet()) shouldBe "catppuccin-mocha-lavender"
            ThemeIds.free(name = " Night! ", taken = setOf("night", "night-2")) shouldBe "night-3"
            ThemeIds.free(name = "\u591c", taken = emptySet()) shouldBe "theme"
            ThemeIds.free(name = "a".repeat(ColorScheme.MAX_NAME_LENGTH), taken = emptySet()).length shouldBe ID_LENGTH
        }

        test("consists of letters, digits, dots and hyphens") {
            ThemeEntry.isIdValid("com.acme.night") shouldBe true
            listOf("", "Night", "-night", "a/b", "a b").forEach { id -> ThemeEntry.isIdValid(id) shouldBe false }
            shouldThrow<IllegalArgumentException> { entry(id = "../night", name = "Night") }
        }
    }

    test("an entry is equal by what it says") {
        entry() shouldBe entry()
        entry().hashCode() shouldBe entry().hashCode()
        entry() shouldNotBe entry(origin = ThemeOrigin.System)
        entry().isOwn shouldBe true
        "${entry()}" shouldBe "ThemeEntry(meadow, User)"
    }
})
