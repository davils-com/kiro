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

package com.davils.kiro.application.addon.shortcut.key

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.fixture.keys
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.subsequence
import io.kotest.property.checkAll

private const val LONGEST: Int = 200

private val allKeys: List<String> = Shortcut.NAMED_KEYS.toList() + ('A'..'Z').map(Char::toString) + "0" + "9"

private val shortcuts: Arb<Shortcut> = Arb.element(allKeys).map { key -> shortcut(key) }

private val held: Arb<Set<KeyModifier>> = Arb.subsequence(KeyModifier.entries).map(List<KeyModifier>::toSet)

class KeySequenceTest : FunSpec({
    context("the text of a sequence") {
        test("is read with its modifiers and shortcuts") {
            val save = shortcut("S", KeyModifier.Primary, KeyModifier.Shift)
            KeySequence.parse("Primary+Shift+S") shouldBe sequence(save)
            KeySequence.parse("primary+k PRIMARY+s") shouldBe
                sequence(shortcut("K", KeyModifier.Primary), shortcut("S", KeyModifier.Primary))
            KeySequence.parse("f5") shouldBe sequence(shortcut("F5"))
        }

        test("reads back what it wrote") {
            checkAll(Arb.list(shortcuts, 1..Limits.MAX_STROKES), held) { found, modifiers ->
                val written = KeySequence(found.map { shortcut -> Shortcut(shortcut.key, modifiers) })
                KeySequence.parse(written.text) shouldBe written
            }
        }

        test("is refused when it breaks the grammar") {
            listOf(
                "", " ", "+", "Primary", "Primary+", "+S", "Primary++S", "Primary+Primary+S", "S+Primary", "Primary+ß",
                "Primary+S ", " Primary+S", "Primary+S  Primary+K", "A B C D", "F25", "Hyper+S", "Primary-S",
                "S\n", "S\u0000",
                "A".repeat(Limits.MAX_BINDING_LENGTH + 1),
            ).forEach { text -> KeySequence.parse(text) shouldBe null }
        }

        test("never fails on any text") {
            checkAll(Arb.string(0..LONGEST)) { text ->
                val found = KeySequence.parse(text)
                (found == null || found.shortcuts.size in 1..Limits.MAX_STROKES) shouldBe true
            }
        }
    }

    context("what a person reads") {
        test("follows the platform") {
            val search = shortcut("K", KeyModifier.Primary, KeyModifier.Shift)
            shortcutText(search, KeyPlatform.MacOs) shouldBe "\u21E7\u2318K"
            shortcutText(search, KeyPlatform.AppleBrowser) shouldBe "\u21E7\u2318K"
            shortcutText(search, KeyPlatform.Desktop) shouldBe "Ctrl+Shift+K"
            shortcutText(search, KeyPlatform.Browser) shouldBe "Ctrl+Shift+K"
        }

        test("shows signs and arrows as they are printed on the keys") {
            shortcutText(shortcut("LeftBracket", KeyModifier.Primary), KeyPlatform.MacOs) shouldBe "\u2318["
            shortcutText(shortcut("Comma", KeyModifier.Primary), KeyPlatform.Desktop) shouldBe "Ctrl+,"
            shortcutText(shortcut("Left", KeyModifier.Alt), KeyPlatform.MacOs) shouldBe "\u2325\u2190"
            shortcutText(shortcut("Left", KeyModifier.Alt), KeyPlatform.Desktop) shouldBe "Alt+Left"
        }

        test("shows a sequence in the order it is pressed") {
            shortcutText(keys("Primary+K Primary+S"), KeyPlatform.Desktop) shouldBe "Ctrl+K Ctrl+S"
            shortcutText(shortcut("A")) shouldBe shortcutText(sequence(shortcut("A")))
        }
    }

    test("values are equal by what they hold") {
        shortcut("S", KeyModifier.Alt) shouldBe shortcut("S", KeyModifier.Alt)
        shortcut("S", KeyModifier.Alt).hashCode() shouldBe shortcut("S", KeyModifier.Alt).hashCode()
        shortcut("S", KeyModifier.Alt) shouldNotBe shortcut("S")
        "${shortcut("S", KeyModifier.Alt)}" shouldBe "Shortcut(S, modifiers=[Alt])"
        keys("A B").hashCode() shouldBe keys("A B").hashCode()
        "${keys("Alt+A B")}" shouldBe "KeySequence(Alt+A B)"
        shortcut("Hyper").isValid shouldBe false
    }
})
