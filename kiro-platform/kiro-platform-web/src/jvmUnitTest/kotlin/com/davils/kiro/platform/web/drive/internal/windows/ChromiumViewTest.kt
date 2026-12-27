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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.fixture.WatchedChromium
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewCommand
import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import java.awt.event.KeyEvent

private const val DELETE: Int = 0x2E
private const val HELD: Int = 3
private const val MANY: Int = 257
private const val WINDOW: Long = 0x1_2345_6789L

class ChromiumViewTest : FunSpec({
    test("the view goes into a window and out of it") {
        val watched = WatchedChromium()

        watched.view.attach(window = WINDOW, isBelow = false)
        watched.view.detach()

        watched.sent shouldContainExactly listOf(
            command(RemoteCommand.Attach) { val _ = wide(WINDOW) },
            command(RemoteCommand.Attach) { val _ = wide(0L) },
        )
    }

    test("a place without an end counts as nothing") {
        val watched = WatchedChromium()
        val bounds = ViewBounds(left = 1.0, top = 2.0, width = Double.POSITIVE_INFINITY, height = 2.0)

        watched.view.place(bounds = bounds, clip = ViewBounds(left = 1.0, top = 2.0, width = 1.0, height = 2.0))

        watched.sent.single() shouldBe command(RemoteCommand.Place) {
            listOf(1.0, 2.0, 0.0, 2.0, 1.0, 2.0, 1.0, 2.0).forEach { length -> val _ = decimal(length) }
        }
    }

    test("the keyboard comes and goes with the page") {
        val watched = WatchedChromium()

        watched.hears(event = RemoteEvent.Focused, isSet = true)
        watched.view.focus.value shouldBe true
        watched.view.clear()
        watched.view.focus.value shouldBe false
        watched.view.focus(isFocused = true)
        watched.sent.single() shouldBe command(RemoteCommand.Focus) { val _ = flag(true) }
    }

    test("tab leaves the page in its direction") {
        val watched = WatchedChromium()
        val exit = async(start = CoroutineStart.UNDISPATCHED) { watched.view.exits.first() }

        watched.hears(event = RemoteEvent.Left, isSet = true)

        exit.await() shouldBe true
    }

    test("a key of the application stays with it while the page has the keyboard") {
        val watched = WatchedChromium()
        val stop = ViewKey(KeyEvent.VK_F12)
        val delete = ViewKey(KeyEvent.VK_DELETE, setOf(ViewModifier.Control, ViewModifier.Shift))
        val pressed = async(start = CoroutineStart.UNDISPATCHED) { watched.view.presses.first() }

        watched.view.keep(setOf(stop, delete))
        watched.hears(RemoteEvent.Pressed) { val _ = number(DELETE).number(0) }
        watched.hears(RemoteEvent.Pressed) { val _ = number(DELETE).number(HELD) }

        watched.sent.single() shouldBe command(RemoteCommand.Keep) {
            listOf(2, KeyEvent.VK_F12, 0, DELETE, HELD).forEach { value -> val _ = number(value) }
        }
        pressed.await() shouldBe delete
    }

    test("nobody keeps keys without end") {
        val many = List(MANY) { code -> ViewKey(code) }

        shouldThrow<IllegalArgumentException> { WatchedChromium().view.keep(many.toSet()) }
    }

    test("the pointer needs no help, for the window of the page gets it itself") {
        val watched = WatchedChromium()

        watched.view.reach(isOpen = true)
        watched.view.replay(0L)
        watched.view.edit(ViewCommand.Copy)

        watched.sent.shouldBeEmpty()
    }
})
