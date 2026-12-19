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

package com.davils.kiro.application.addon.shortcut

import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.codesOf
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ONE: String = "one"

private const val TWO: String = "two"

private const val SAVE: String = "save"

private const val SAVE_KEYS: String = "Primary+S"

private fun described(block: ShortcutsBuilder.() -> Unit): ShortcutsConfiguration {
    val builder = ShortcutsBuilder()
    builder.block()
    return builder.build()
}

class ShortcutsBuilderTest : FunSpec({
    context("a description") {
        test("holds the actions and those it handles") {
            val described = described {
                actions(actionOf("editor.save", SAVE_KEYS, context = Editor))
                handle(actionOf("search", "Primary+F")) {}
            }
            described.actions.map { action -> action.id } shouldBe listOf("editor.save", "search")
            "$described" shouldBe "ShortcutsConfiguration(actions=2, handlings=1)"
        }

        test("refuses the same keys on any platform, whichever it runs on") {
            codesOf {
                described { actions(actionOf(ONE, SAVE_KEYS), actionOf(TWO, SAVE_KEYS)) }
            } shouldBe setOf(ViolationCodes.CONFLICT)
            codesOf {
                described { actions(actionOf(ONE, SAVE_KEYS), actionOf(TWO, "Meta+S")) }
            } shouldBe setOf(ViolationCodes.CONFLICT)
            codesOf {
                described {
                    val browser = actionOf(TWO, "F2") { browser(shortcut("S", KeyModifier.Control)) }
                    actions(actionOf(ONE, "Control+S"), browser)
                }
            } shouldBe setOf(ViolationCodes.CONFLICT)
        }

        test("refuses a shortcut that begins the sequence of another action") {
            codesOf {
                described { actions(actionOf(ONE, "Primary+K"), actionOf(TWO, "Primary+K S")) }
            } shouldBe setOf(ViolationCodes.CONFLICT)
        }

        test("refuses an id twice and handlers that cannot work") {
            val save = actionOf(SAVE, SAVE_KEYS)
            codesOf { described { actions(save, actionOf(SAVE, "F2")) } } shouldBe
                setOf(ViolationCodes.DUPLICATE_ACTION)
            val twice = codesOf {
                described {
                    handle(save) {}
                    handle(save) {}
                }
            }
            twice shouldBe setOf(ViolationCodes.INVALID_HANDLER)
            codesOf { described { handle(actionOf("remove", "Delete", context = Editor)) {} } } shouldBe
                setOf(ViolationCodes.INVALID_HANDLER)
        }

        test("may not grow without an end") {
            val many = List(Limits.MAX_ACTIONS + 1) { index -> actionOf("action-$index") }
            codesOf { described { many.forEach { action -> actions(action) } } } shouldBe setOf(ViolationCodes.TOO_MANY)
        }
    }

    test("a handling belongs to the whole application") {
        "${shortcutHandling(actionOf(SAVE)) {}}" shouldBe "ShortcutHandling(save)"
        shouldThrow<IllegalArgumentException> { shortcutHandling(actionOf(SAVE, context = Editor)) {} }
    }
})
