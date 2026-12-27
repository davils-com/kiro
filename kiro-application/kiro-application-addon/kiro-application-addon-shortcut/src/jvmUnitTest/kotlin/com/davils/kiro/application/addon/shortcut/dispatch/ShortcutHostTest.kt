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

package com.davils.kiro.application.addon.shortcut.dispatch

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.PrimaryKey
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.focusedNode
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.primary
import com.davils.kiro.application.addon.shortcut.bench.still
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.Listing
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore
import com.davils.kiro.application.addon.shortcut.keymap.impl
import com.davils.kiro.application.addon.shortcut.overview.PendingShortcut
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.HostKey
import com.davils.kiro.ui.core.focus.HostKeys
import com.davils.kiro.ui.core.focus.LocalHostKeys
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.principal.Principal
import com.davils.kore.core.principal.PrincipalKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration

private const val ALARM: String = "alarm"

private const val LONG_WAIT: Long = 2_000L

private const val HOLD: Long = 1_000L
private const val REPEAT: Long = 50L
private const val MINUTES: Long = 180_000L

private const val CLOSE: String = "close"

private const val INSIDE: String = "inside"

private const val RIGHT: String = "right"

private const val LEFT: String = "left"

private const val FIELD: String = "field"

private const val SAVED: String = "saved"

private const val REMOVED: String = "removed"

private const val BUTTON: String = "button"

private const val SAVE_KEYS: String = "Primary+S"

private const val LABEL: String = "Button"

private const val APPLICATION: String = "application"

private const val PENDING: String = "pending"

private const val STOP: String = "stop"

private const val STOP_KEYS: String = "F12"

private const val ALL: String = "all"
private const val ALL_KEYS: String = "Primary+K S"
private const val EDITOR_ALL: String = "editor.all"

private val isApple: Boolean = KeyPlatform.current().isApple

private val save: ShortcutAction = actionOf("save", SAVE_KEYS)

private val remove: ShortcutAction = actionOf("editor.remove", "D", "Delete", context = Editor)

@OptIn(ExperimentalTestApi::class)
class ShortcutHostTest : FunSpec({
    context("an action of the whole application") {
        test("starts at once, before anything is focused") {
            bench({ log -> handle(save) { log += SAVED } }) {
                show { Button(onClick = {}) { Text(LABEL) } }
                primary(Key.S)
                press(Key.S)
                press(key = Key.S, held = listOf(PrimaryKey, Key.ShiftLeft))
                log shouldBe listOf(SAVED)
            }
        }

        test("starts the last enabled handler of the window before that of the application") {
            var isEnabled by mutableStateOf(true)
            bench({ log -> handle(save) { log += APPLICATION } }) {
                show {
                    ShortcutHandler(save) { log += "window" }
                    ShortcutHandler(save, isEnabled = isEnabled) { log += "page" }
                }
                primary(Key.S)
                isEnabled = false
                waitForIdle()
                primary(Key.S)
                log shouldBe listOf("page", "window")
            }
        }

        test("leaves its keys to others while nothing handles it") {
            bench({ actions(save) }) {
                show { Button(onClick = {}) { Text(LABEL) } }
                primary(Key.S)
                log.shouldBeEmpty()
            }
        }

        test("follows a changed binding at once") {
            bench({ log -> handle(save) { log += SAVED } }) {
                show {}
                runOnIdle { runBlocking { keymap.rebind(save, listOf(keys("F2"))) } }
                primary(Key.S)
                press(Key.F2)
                log shouldBe listOf(SAVED)
            }
        }
    }

    context("an action of a context") {
        test("starts only while the focus is inside") {
            bench {
                show {
                    ShortcutScope(Editor) {
                        ShortcutHandler(remove) { log += REMOVED }
                        Button(onClick = {}, Modifier.testTag(INSIDE)) { Text("Inside") }
                    }
                    Button(onClick = {}, Modifier.testTag("outside")) { Text("Outside") }
                }
                onNodeWithTag("outside").requestFocus()
                press(Key.D)
                log.shouldBeEmpty()
                onNodeWithTag(INSIDE).requestFocus()
                press(Key.D)
                press(Key.Delete)
                log shouldBe listOf(REMOVED, REMOVED)
            }
        }

        test("applies at once when its scope takes the focus") {
            bench {
                show {
                    ShortcutScope(Editor, isFocusTaken = true) { ShortcutHandler(remove) { log += REMOVED } }
                }
                press(Key.D)
                log shouldBe listOf(REMOVED)
            }
        }

        test("goes before the one around it and before the whole application") {
            val inner = actionOf("listing.save", SAVE_KEYS, context = Listing)
            val outer = actionOf("editor.save", SAVE_KEYS, context = Editor)
            bench({ log -> handle(save) { log += APPLICATION } }) {
                show {
                    ShortcutScope(Editor) {
                        ShortcutHandler(outer) { log += "outer" }
                        ShortcutScope(Listing) {
                            ShortcutHandler(inner) { log += "inner" }
                            Button(onClick = {}, Modifier.testTag("listing")) { Text("Listing") }
                        }
                        Button(onClick = {}, Modifier.testTag("editor")) { Text("Editor") }
                    }
                    Button(onClick = {}, Modifier.testTag("rest")) { Text("Rest") }
                }
                listOf("listing", "editor", "rest").forEach { tag ->
                    onNodeWithTag(tag).requestFocus()
                    primary(Key.S)
                }
                log shouldBe listOf("inner", "outer", APPLICATION)
            }
        }
    }

    context("a text field") {
        test("keeps the keys that type and those it edits with") {
            var text by mutableStateOf("word")
            val all = actionOf(ALL, "Primary+A")
            bench({ log -> handle(all) { log += ALL } }) {
                show {
                    ShortcutScope(Editor) {
                        ShortcutHandler(remove) { log += REMOVED }
                        Input(value = text, onValueChange = { typed -> text = typed }, Modifier.testTag(FIELD))
                    }
                }
                onNodeWithTag(FIELD).requestFocus()
                press(Key.D)
                primary(Key.A)
                press(Key.Delete)
                log.shouldBeEmpty()
                text shouldBe ""
            }
        }

        test("keeps the keys that type a sign on some keyboards") {
            val held = listOf(Key.AltLeft).takeIf { KeyPlatform.current().isApple }
                ?: listOf(Key.CtrlLeft, Key.AltLeft)
            val sign = actionOf("sign", "Alt+L", "Control+Alt+L")
            bench({ log -> handle(sign) { log += "sign" } }) {
                show {
                    Input(value = "", onValueChange = {}, Modifier.testTag(FIELD))
                    Button(onClick = {}, Modifier.testTag(BUTTON)) { Text(LABEL) }
                }
                onNodeWithTag(FIELD).requestFocus()
                press(key = Key.L, held = held)
                log.shouldBeEmpty()
                onNodeWithTag(BUTTON).requestFocus()
                press(key = Key.L, held = held)
                log shouldBe listOf("sign")
            }
        }

        test("lets a key pass that it does not need") {
            bench({ log -> handle(save) { log += SAVED } }) {
                show { Input(value = "", onValueChange = {}, Modifier.testTag(FIELD)) }
                onNodeWithTag(FIELD).requestFocus()
                primary(Key.S)
                log shouldBe listOf(SAVED)
            }
        }

        test("comes after an action that goes first") {
            val stop = actionOf(STOP, "Primary+A") { isPreemptive = true }
            bench({ log -> handle(stop) { log += STOP } }) {
                show { Input(value = "", onValueChange = {}, Modifier.testTag(FIELD)) }
                onNodeWithTag(FIELD).requestFocus()
                primary(Key.A)
                log shouldBe listOf(STOP)
            }
        }
    }

    context("a part that hides its keys from the window") {
        val stop = actionOf(STOP, STOP_KEYS, SAVE_KEYS) { isPreemptive = true }
        val f12 = HostKey(Key.F12)
        val primaryS = HostKey(key = Key.S, isControlHeld = !isApple, isMetaHeld = isApple)

        test("is told the keys that go first, follows a changed binding and starts them") {
            val found = MutableStateFlow<HostKeys?>(null)
            bench({ log ->
                handle(stop) { log += STOP }
                handle(actionOf("later", "F3")) { log += REMOVED }
            }) {
                show { found.value = LocalHostKeys.current }
                val host = found.value.shouldNotBeNull()
                runBlocking { host.keys.first() } shouldBe setOf(f12, primaryS)
                host.press(f12) shouldBe true
                waitForIdle()
                host.press(HostKey(Key.F3)) shouldBe false
                host.press(HostKey(Key.VolumeUp)) shouldBe false
                runOnIdle { runBlocking { keymap.rebind(stop, listOf(keys("Primary+Alt+Shift+F2"))) } }
                val changed = HostKey(
                    key = Key.F2,
                    isControlHeld = !isApple,
                    isAltHeld = true,
                    isShiftHeld = true,
                    isMetaHeld = isApple,
                )
                runBlocking { host.keys.first() } shouldBe setOf(changed)
                host.press(f12) shouldBe false
                host.press(changed) shouldBe true
                waitForIdle()
                log shouldBe listOf(STOP, STOP)
                "$host" shouldBe "PreemptiveKeys()"
            }
        }

        test("starts in a dialog only what is meant for it") {
            val inDialogs = actionOf(ALARM, "F9") {
                isPreemptive = true
                isAvailableInDialogs = true
            }
            val found = MutableStateFlow<HostKeys?>(null)
            bench({ log ->
                handle(stop) { log += STOP }
                handle(inDialogs) { log += ALARM }
            }) {
                show {
                    Dialog(open = true, onOpenChange = {}) {
                        ShortcutLayer { ShortcutScope(Editor) { found.value = LocalHostKeys.current } }
                    }
                }
                val host = found.value.shouldNotBeNull()
                host.press(f12) shouldBe false
                host.press(HostKey(Key.F9)) shouldBe true
                waitForIdle()
                log shouldBe listOf(ALARM)
            }
        }
    }

    context("a dialog") {
        test("lets the whole application rest, but not its own scopes and what is meant for dialogs") {
            val stop = actionOf(STOP, STOP_KEYS) { isAvailableInDialogs = true }
            val close = actionOf(CLOSE, "F11") { isAvailableInDialogs = true }
            bench({ log ->
                handle(save) { log += SAVED }
                handle(stop) { log += STOP }
            }) {
                show {
                    Dialog(open = true, onOpenChange = {}) {
                        ShortcutLayer {
                            ShortcutHandler(close) { log += CLOSE }
                            ShortcutScope(Editor, isFocusTaken = true) {
                                ShortcutHandler(remove) { log += REMOVED }
                                Button(onClick = {}) { Text(LABEL) }
                            }
                        }
                    }
                }
                primary(Key.S)
                press(Key.F12)
                press(Key.D)
                press(Key.F11)
                log shouldBe listOf(STOP, REMOVED, CLOSE)
            }
        }
    }

    context("a sequence") {
        val all = actionOf("save.all", ALL_KEYS)
        val none = actionOf("close.all", "Primary+K Primary+W")

        test("starts after its last key and shows what it waits for") {
            bench({ log ->
                handle(all) { log += ALL }
                handle(none) { log += "none" }
            }) {
                show { PendingShortcut(Modifier.testTag(PENDING)) }
                primary(Key.K)
                onNodeWithTag(PENDING).assertExists()
                press(Key.S)
                onNodeWithTag(PENDING).assertDoesNotExist()
                primary(Key.K)
                primary(Key.W)
                log shouldBe listOf(ALL, "none")
            }
        }

        test("keeps its keys from a text field once it has begun") {
            var text by mutableStateOf("")
            bench({ log -> handle(all) { log += ALL } }) {
                show { Input(value = text, onValueChange = { typed -> text = typed }, Modifier.testTag(FIELD)) }
                onNodeWithTag(FIELD).requestFocus()
                primary(Key.K)
                press(Key.S)
                log shouldBe listOf(ALL)
                text shouldBe ""
            }
        }

        test("ends with Escape, with a wrong key and when its time is over") {
            bench({ log -> handle(all) { log += ALL } }) {
                show {}
                primary(Key.K)
                press(Key.Escape)
                press(Key.S)
                primary(Key.K)
                press(Key.X)
                press(Key.S)
                primary(Key.K)
                mainClock.advanceTimeBy(LONG_WAIT)
                waitForIdle()
                press(Key.S)
                log.shouldBeEmpty()
            }
        }

        test("ends when the window loses the focus") {
            val window = object : WindowInfo {
                override var isWindowFocused: Boolean by mutableStateOf(true)
            }
            bench({ log -> handle(all) { log += ALL } }) {
                setContent {
                    CompositionLocalProvider(LocalWindowInfo provides window) {
                        ThemeProvider(theme = still) {
                            ShortcutHost(keymap) { PendingShortcut(Modifier.testTag(PENDING)) }
                        }
                    }
                }
                waitForIdle()
                primary(Key.K)
                onNodeWithTag(PENDING).assertExists()
                window.isWindowFocused = false
                waitForIdle()
                onNodeWithTag(PENDING).assertDoesNotExist()
            }
        }

        test("ends when the focus leaves the context it began in") {
            val local = actionOf(EDITOR_ALL, ALL_KEYS, context = Editor)
            bench {
                show {
                    ShortcutScope(Editor) {
                        ShortcutHandler(local) { log += ALL }
                        Button(onClick = {}, Modifier.testTag(INSIDE)) { Text(LABEL) }
                    }
                    Button(onClick = {}, Modifier.testTag(BUTTON)) { Text(LABEL) }
                }
                onNodeWithTag(INSIDE).requestFocus()
                primary(Key.K)
                onNodeWithTag(BUTTON).requestFocus()
                waitForIdle()
                press(Key.S)
                log.shouldBeEmpty()
                onNodeWithTag(INSIDE).requestFocus()
                primary(Key.K)
                press(Key.S)
                log shouldBe listOf(ALL)
            }
        }

        test("ends when a dialog opens over it") {
            var isOpen by mutableStateOf(false)
            bench({ log -> handle(all) { log += ALL } }) {
                show {
                    Dialog(open = isOpen, onOpenChange = {}) { ShortcutLayer { Button(onClick = {}) { Text(LABEL) } } }
                }
                primary(Key.K)
                isOpen = true
                waitForIdle()
                press(Key.S)
                log.shouldBeEmpty()
            }
        }

        test("ends for an action that goes first, which starts at once") {
            val stop = actionOf(STOP, STOP_KEYS) {
                isPreemptive = true
                isAvailableInDialogs = true
            }
            var isOpen by mutableStateOf(false)
            val local = actionOf(EDITOR_ALL, ALL_KEYS, context = Editor)
            bench({ log ->
                handle(all) { log += ALL }
                handle(stop) { log += STOP }
            }) {
                show {
                    PendingShortcut(Modifier.testTag(PENDING))
                    Dialog(open = isOpen, onOpenChange = {}) {
                        ShortcutLayer {
                            ShortcutScope(Editor, isFocusTaken = true) {
                                ShortcutHandler(local) { log += ALL }
                                Button(onClick = {}) { Text(LABEL) }
                            }
                        }
                    }
                }
                primary(Key.K)
                press(Key.F12)
                log shouldBe listOf(STOP)
                onNodeWithTag(PENDING).assertDoesNotExist()
                press(Key.S)
                isOpen = true
                waitForIdle()
                primary(Key.K)
                press(Key.F12)
                press(Key.S)
                log shouldBe listOf(STOP, STOP)
            }
        }

        test("goes on when an action that goes first has no handler") {
            val first = actionOf("first", STOP_KEYS) { isPreemptive = true }
            val late = actionOf("late", "Primary+K F12")
            bench({ log ->
                actions(first)
                handle(late) { log += "late" }
            }) {
                show {}
                primary(Key.K)
                press(Key.F12)
                log shouldBe listOf("late")
            }
        }

        test("waits without an end when its time is zero") {
            val endless = object : ShortcutStore {
                override val overrides: StateFlow<ShortcutOverrides> =
                    MutableStateFlow(ShortcutOverrides(sequenceTimeout = Duration.ZERO))

                override suspend fun change(action: String, bindings: List<String>?): Boolean = false
            }
            bench({ log -> handle(all) { log += ALL } }) {
                keymap.impl.keepIn { endless }
                show {}
                primary(Key.K)
                mainClock.advanceTimeBy(MINUTES)
                waitForIdle()
                press(Key.S)
                log shouldBe listOf(ALL)
            }
        }

        test("of the whole application works in a dialog when its action does") {
            val lasting = actionOf("help.all", ALL_KEYS) { isAvailableInDialogs = true }
            bench({ log -> handle(lasting) { log += ALL } }) {
                show {
                    Dialog(open = true, onOpenChange = {}) {
                        ShortcutLayer { Button(onClick = {}, Modifier.testTag(INSIDE)) { Text(LABEL) } }
                    }
                }
                onNodeWithTag(INSIDE).requestFocus()
                primary(Key.K)
                press(Key.S)
                log shouldBe listOf(ALL)
            }
        }

        test("counts its first key once, however long it is held") {
            bench({ log -> handle(all) { log += ALL } }) {
                show { PendingShortcut(Modifier.testTag(PENDING)) }
                listOf(HOLD, HOLD + REPEAT).forEach { time ->
                    focusedNode().performKeyInput {
                        keyDown(PrimaryKey)
                        keyDown(Key.K)
                        advanceEventTime(time)
                        keyUp(Key.K)
                        keyUp(PrimaryKey)
                    }
                    waitForIdle()
                    onNodeWithTag(PENDING).assertExists()
                    press(Key.S)
                }
                log shouldBe listOf(ALL, ALL)
            }
        }

        test("does not begin when nothing handles it") {
            bench({ actions(all) }) {
                show { PendingShortcut(Modifier.testTag(PENDING)) }
                primary(Key.K)
                onNodeWithTag(PENDING).assertDoesNotExist()
            }
        }
    }

    context("safety") {
        test("a held key starts an action once, unless it may repeat") {
            val zoom = actionOf("zoom", "F8") { isRepeatable = true }
            bench({ log ->
                handle(save) { log += SAVED }
                handle(zoom) { log += "zoom" }
            }) {
                show {}
                focusedNode().performKeyInput {
                    keyDown(PrimaryKey)
                    keyDown(Key.S)
                    advanceEventTime(HOLD)
                    keyUp(Key.S)
                    keyUp(PrimaryKey)
                    keyDown(Key.F8)
                    advanceEventTime(HOLD)
                    keyUp(Key.F8)
                }
                waitForIdle()
                log.count { entry -> entry == SAVED } shouldBe 1
                (log.count { entry -> entry == "zoom" } > 1) shouldBe true
            }
        }

        test("an action does not start again while it runs, and a failure does not end it for good") {
            val gate = CompletableDeferred<Unit>()
            bench({ log ->
                handle(save) {
                    log += SAVED
                    gate.await()
                    error("broken")
                }
            }) {
                show {}
                primary(Key.S)
                primary(Key.S)
                log shouldBe listOf(SAVED)
                gate.complete(Unit)
                waitForIdle()
                primary(Key.S)
                log shouldBe listOf(SAVED, SAVED)
            }
        }

        test("an action with roles is refused without a principal that has them") {
            val principals = MutableStateFlow<Principal?>(null)
            val stop = actionOf(STOP, STOP_KEYS) { roles("operator") }
            bench({ log ->
                principal(principals)
                handle(stop) { log += STOP }
            }) {
                show {}
                press(Key.F12)
                principals.value = Principal(id = "ada", kind = PrincipalKind.User, roles = setOf("guest"))
                press(Key.F12)
                log.shouldBeEmpty()
                principals.value = Principal(id = "ada", kind = PrincipalKind.User, roles = setOf("operator"))
                press(Key.F12)
                log shouldBe listOf(STOP)
            }
        }

        test("a handler outside of the scope of its action never starts") {
            bench {
                show {
                    ShortcutHandler(remove) { log += REMOVED }
                    Button(onClick = {}) { Text(LABEL) }
                }
                press(Key.D)
                log.shouldBeEmpty()
                val known = keymap.actions.value
                known shouldBe listOf(remove)
            }
        }

        test("content without a host is shown as it is") {
            runComposeUiTest {
                setContent {
                    ShortcutScope(Editor) {
                        ShortcutHandler(remove) {}
                        ShortcutLayer { Box(Modifier.testTag(INSIDE)) }
                    }
                }
                onNodeWithTag(INSIDE).assertExists()
            }
        }

        test("the same action of two places runs in each of them") {
            val gate = CompletableDeferred<Unit>()
            bench {
                show {
                    listOf(LEFT, RIGHT).forEach { place ->
                        ShortcutScope(Editor) {
                            ShortcutHandler(remove) {
                                log += place
                                gate.await()
                            }
                            Button(onClick = {}, Modifier.testTag(place)) { Text(LABEL) }
                        }
                    }
                }
                listOf(LEFT, LEFT, RIGHT).forEach { place ->
                    onNodeWithTag(place).requestFocus()
                    press(Key.D)
                }
                log shouldBe listOf(LEFT, RIGHT)
                gate.complete(Unit)
            }
        }

        test("what the system carries out itself is left to it, also when it goes first") {
            val stop = actionOf(STOP, STOP_KEYS) { isPreemptive = true }
            bench({ log ->
                handle(save) { log += SAVED }
                handle(stop) { log += STOP }
            }) {
                val claims = mutableListOf<KeyClaims>()
                show { LocalKeyClaims.current?.let { found -> claims += found } }
                claims.first().claim(owner = this, bindings = setOf(keys(SAVE_KEYS), keys(STOP_KEYS)))
                primary(Key.S)
                press(Key.F12)
                log.shouldBeEmpty()
                claims.first().release(this)
                primary(Key.S)
                log shouldBe listOf(SAVED)
            }
        }

        test("the keys still work after the focused element disappeared or was disabled") {
            var isShown by mutableStateOf(true)
            var isEnabled by mutableStateOf(true)
            bench({ log -> handle(save) { log += SAVED } }) {
                show {
                    if (isShown) Button(onClick = {}, Modifier.testTag(BUTTON), enabled = isEnabled) { Text("Save") }
                }
                onNodeWithTag(BUTTON).requestFocus()
                isEnabled = false
                waitForIdle()
                primary(Key.S)
                isEnabled = true
                waitForIdle()
                onNodeWithTag(BUTTON).requestFocus()
                isShown = false
                waitForIdle()
                primary(Key.S)
                log shouldBe listOf(SAVED, SAVED)
            }
        }
    }
})
