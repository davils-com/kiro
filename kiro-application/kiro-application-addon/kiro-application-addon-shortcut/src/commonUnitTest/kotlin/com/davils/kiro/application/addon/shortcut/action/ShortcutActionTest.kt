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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.shortcut.action

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.ViolationCodes
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.codesOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val NAME: String = "a"

private const val TITLE: String = "A"

private const val STOP: String = "stop"

private const val STOP_KEYS: String = "F12"

private const val BACK_KEYS: String = "Alt+Left"

class ShortcutActionTest : FunSpec({
    context("the default bindings") {
        test("are the same everywhere unless a platform has its own") {
            val back = actionOf("back", BACK_KEYS) {
                apple(shortcut("LeftBracket", KeyModifier.Primary))
            }
            back.defaultsOn(KeyPlatform.Desktop) shouldBe listOf(keys(BACK_KEYS))
            back.defaultsOn(KeyPlatform.Browser) shouldBe listOf(keys(BACK_KEYS))
            back.defaultsOn(KeyPlatform.MacOs) shouldBe listOf(keys("Primary+LeftBracket"))
            back.defaultsOn(KeyPlatform.AppleBrowser) shouldBe listOf(keys("Primary+LeftBracket"))
        }

        test("in a browser win over those of Apple and may be none") {
            val open = actionOf("open", "Primary+T") {
                apple(shortcut("O", KeyModifier.Primary))
                browser()
            }
            open.defaultsOn(KeyPlatform.MacOs) shouldBe listOf(keys("Primary+O"))
            open.defaultsOn(KeyPlatform.AppleBrowser) shouldBe emptyList()
        }
    }

    context("a description") {
        test("needs a valid id and title") {
            codesOf { actionOf("Editor Save") } shouldBe setOf(ViolationCodes.INVALID_ID)
            codesOf { shortcutAction(id = NAME, title = " ") } shouldBe setOf(ViolationCodes.INVALID_TITLE)
            codesOf { shortcutAction(id = NAME, title = NAME.repeat(Limits.MAX_TITLE_LENGTH + 1)) } shouldBe
                setOf(ViolationCodes.INVALID_TITLE)
            val unnamed = shortcutContext(id = "No Id", title = "")
            codesOf { shortcutAction(id = NAME, title = TITLE, context = unnamed) } shouldBe
                setOf(ViolationCodes.INVALID_ID, ViolationCodes.INVALID_TITLE)
        }

        test("takes a translated title, which follows the language") {
            val title = Message.translated(id = "save", arguments = emptyList()) { formats -> "${formats.language}" }
            val context = shortcutContext(id = NAME, title = title)
            val save = shortcutAction(id = NAME, title = title, context = context)
            save.title shouldBe title
            save.context?.title shouldBe title
            shortcutAction(id = NAME, title = TITLE).title.literal shouldBe TITLE
        }

        test("refuses keys that type text in the whole application, but not in a context") {
            listOf("S", "Shift+S", "Space", "Comma", "S Primary+S").forEach { text ->
                codesOf { actionOf(NAME, text) } shouldBe setOf(ViolationCodes.INVALID_BINDING)
                actionOf(NAME, text, context = Editor).context shouldBe Editor
            }
            listOf("F5", "Delete", "Primary+S", "Primary+K S").forEach { text -> actionOf(NAME, text).id shouldBe NAME }
        }

        test("leaves the Tab key to the focus and refuses unknown keys and long sequences") {
            codesOf { actionOf(NAME, "Tab", context = Editor) } shouldBe setOf(ViolationCodes.INVALID_BINDING)
            codesOf { actionOf(NAME, "Shift+Tab", context = Editor) } shouldBe setOf(ViolationCodes.INVALID_BINDING)
            codesOf { shortcutAction(id = NAME, title = TITLE) { binding(shortcut("Hyper")) } } shouldBe
                setOf(ViolationCodes.INVALID_BINDING)
            val many = List(Limits.MAX_BINDINGS + 1) { index -> "F${index + 1}" }
            codesOf { actionOf(NAME) { many.forEach { key -> binding(shortcut(key)) } } } shouldBe
                setOf(ViolationCodes.TOO_MANY)
        }

        test("goes before the focused element only with keys that element does not need") {
            actionOf(STOP, STOP_KEYS) { isPreemptive = true }.isPreemptive shouldBe true
            codesOf { actionOf(STOP, "Enter") { isPreemptive = true } } shouldBe setOf(ViolationCodes.INVALID_BINDING)
            codesOf { actionOf(STOP, STOP_KEYS, context = Editor) { isPreemptive = true } } shouldBe
                setOf(ViolationCodes.INVALID_OPTION)
            codesOf { actionOf(STOP, STOP_KEYS, context = Editor) { isAvailableInDialogs = true } } shouldBe
                setOf(ViolationCodes.INVALID_OPTION)
        }

        test("goes before the focused element with one shortcut only") {
            listOf("Primary+K F12", "Alt+L", "Control+Alt+Q").forEach { text ->
                codesOf { actionOf(STOP, text) { isPreemptive = true } } shouldBe setOf(ViolationCodes.INVALID_BINDING)
            }
        }

        test("needs a binding on every platform when it is protected") {
            actionOf(STOP, STOP_KEYS) { isProtected = true }.isProtected shouldBe true
            codesOf { actionOf(STOP) { isProtected = true } } shouldBe setOf(ViolationCodes.INVALID_OPTION)
            val withoutBrowser = codesOf {
                actionOf(STOP, STOP_KEYS) {
                    isProtected = true
                    browser()
                }
            }
            withoutBrowser shouldBe setOf(ViolationCodes.INVALID_OPTION)
        }

        test("checks the roles") {
            actionOf(NAME) { roles("operator", "shift-lead") }.roles shouldBe
                setOf("operator", "shift-lead")
            codesOf { actionOf(NAME) { roles("shift lead") } } shouldBe setOf(ViolationCodes.INVALID_ROLE)
            codesOf { actionOf(NAME) { repeat(Limits.MAX_ROLES + 1) { index -> roles("role-$index") } } } shouldBe
                setOf(ViolationCodes.TOO_MANY)
        }
    }

    test("actions and contexts are equal by their id and show nothing else") {
        actionOf(NAME, "F1") shouldBe actionOf(NAME, "F2")
        actionOf(NAME).hashCode() shouldBe actionOf(NAME).hashCode()
        actionOf(NAME) shouldNotBe actionOf("b")
        "${actionOf(NAME)}" shouldBe "ShortcutAction(a)"
        Editor shouldBe shortcutContext(id = "editor", title = "Other")
        "$Editor" shouldBe "ShortcutContext(editor)"
    }
})
