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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.fixture.FakePixels
import com.davils.kiro.platform.web.fixture.WatchedGtk
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewMenu
import com.davils.kiro.platform.web.view.ViewOption
import com.davils.kiro.platform.web.view.ViewPixels
import com.davils.kiro.platform.web.view.ViewPointer
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

private fun RemoteMessage.place() {
    val _ = number(1).number(2)
    val _ = number(3).number(4)
}

private fun chosen(index: Int) = command(RemoteCommand.Chosen) { val _ = number(MENU).number(index) }

private const val MENU: Int = 7
private val place = ViewBounds(left = 1.0, top = 2.0, width = 3.0, height = 4.0)

class GtkViewTest : FunSpec({
    test("a picture can be read, and only then comes the next one") {
        val watched = WatchedGtk()
        val seen = mutableListOf<ViewPixels>()

        watched.view.read(seen::add)
        seen.shouldBeEmpty()
        watched.sent.shouldBeEmpty()
        watched.shares()
        watched.paints(width = 10, height = 5, stride = 48)
        watched.view.paints.value shouldBe 1L
        watched.view.read(seen::add)

        seen.single().toString() shouldBe "ViewPixels(width=10, height=5, stride=48)"
        seen.single().address shouldBe FakePixels().address
        watched.sent shouldBe listOf(command(RemoteCommand.Read))
    }

    test("a picture that does not fit into its memory is refused") {
        val watched = WatchedGtk()

        shouldThrow<IllegalStateException> { watched.paints(width = 1, height = 1, stride = 4) }
        watched.shares()
        shouldThrow<IllegalStateException> { watched.paints(width = 10, height = 30, stride = 40) }
        shouldThrow<IllegalStateException> { watched.paints(width = 10, height = 1, stride = 39) }
        shouldThrow<IllegalStateException> { watched.paints(width = 0, height = 1, stride = 40) }
        shouldThrow<IllegalStateException> { watched.paints(width = 10, height = -1, stride = 40) }
        shouldThrow<IllegalStateException> { WatchedGtk(source = null).shares() }
    }

    test("a page paints once for every time somebody looked") {
        val watched = WatchedGtk()

        watched.shares()
        watched.paints(width = 10, height = 5, stride = 40)
        shouldThrow<IllegalStateException> { watched.paints(width = 10, height = 5, stride = 40) }
        watched.view.read { }
        watched.paints(width = 10, height = 5, stride = 40)

        watched.view.paints.value shouldBe 2L
    }

    test("a picture that is read twice asks for the next one once") {
        val watched = WatchedGtk()

        watched.shares()
        watched.paints(width = 10, height = 5, stride = 40)
        repeat(2) { watched.view.read { } }

        watched.sent shouldBe listOf(command(RemoteCommand.Read))
    }

    test("a picture nobody asked for in this size is thrown away") {
        val watched = WatchedGtk()

        watched.view.resize(width = 10, height = 5, scale = 1.0)
        watched.shares()
        watched.paints(width = 11, height = 5, stride = 44)
        watched.paints(width = 10, height = 6, stride = 40)
        watched.view.paints.value shouldBe 0L
        watched.paints(width = 10, height = 5, stride = 40)

        watched.view.paints.value shouldBe 1L
        watched.sent.drop(1) shouldBe List(2) { command(RemoteCommand.Read) }
    }

    test("memory that is no longer needed is given back") {
        val source = FakePixels()
        val watched = WatchedGtk(source)

        watched.shares()
        watched.view.clear()

        source.isClosed shouldBe true
    }

    test("a page that is gone says so, and nobody reads its last picture") {
        val watched = WatchedGtk()
        val seen = mutableListOf<ViewPixels>()
        watched.view.clear()
        watched.view.paints.value shouldBe 0L
        watched.shares()
        watched.paints(width = 10, height = 5, stride = 40)

        watched.view.clear()
        watched.view.read(seen::add)

        watched.view.paints.value shouldBe 2L
        seen.shouldBeEmpty()
    }

    test("the size stays within what can be painted") {
        val watched = WatchedGtk()

        watched.view.resize(width = 0, height = 99_999, scale = 2.0)
        watched.view.show(true)

        watched.sent shouldBe listOf(
            command(RemoteCommand.Resize) {
                val _ = number(1).number(8_192)
                val _ = decimal(2.0)
            },
            command(RemoteCommand.Show) { val _ = flag(true) },
        )
    }

    test("the pointer and the place to write follow the page") {
        val watched = WatchedGtk()

        watched.hears(RemoteEvent.Pointed) { val _ = byte(2) }
        watched.view.pointer.value shouldBe ViewPointer.Hand
        watched.hears(RemoteEvent.Pointed) { val _ = byte(77) }
        watched.view.pointer.value shouldBe ViewPointer.Arrow
        watched.hears(RemoteEvent.Writing) { flag(true).place() }
        watched.view.writing.value shouldBe place
        watched.hears(RemoteEvent.Writing) { flag(false).place() }
        watched.view.writing.value shouldBe null
    }

    test("a choice is shown, answered and taken back") {
        val watched = WatchedGtk()
        val offer: RemoteMessage.() -> Unit = {
            number(MENU).place()
            val _ = number(2).text("Group")
            val _ = byte(4).text("One")
            val _ = byte(3)
        }
        watched.hears(event = RemoteEvent.Menu, fill = offer)

        watched.view.menu.value shouldBe ViewMenu(
            bounds = place,
            options = listOf(
                ViewOption(label = "Group", isEnabled = false, isTitle = true),
                ViewOption(label = "One", isSelected = true),
            ),
        )
        watched.view.choose(1)
        watched.view.menu.value shouldBe null
        watched.view.choose(null)
        watched.hears(event = RemoteEvent.Menu, fill = offer)
        watched.hears(RemoteEvent.MenuClosed)
        watched.view.menu.value shouldBe null
        watched.sent shouldBe listOf(1, -1).map { index -> chosen(index) }
    }

    test("a choice lies within its page, and one that lies outside is not shown") {
        val watched = WatchedGtk()

        fun offers(left: Int, height: Int) = watched.hears(RemoteEvent.Menu) {
            val _ = number(MENU).number(left)
            val _ = number(2).number(Int.MAX_VALUE)
            val _ = number(height).number(0)
        }
        watched.view.resize(width = 10, height = 10, scale = 1.0)

        offers(left = 1, height = Int.MAX_VALUE)
        val menu = watched.view.menu.value
        menu?.bounds shouldBe ViewBounds(left = 1.0, top = 2.0, width = 9.0, height = 8.0)
        watched.sent.size shouldBe 1
        offers(left = 10, height = 1)
        offers(left = 1, height = -1)

        watched.view.menu.value shouldBe null
        watched.sent.drop(1) shouldBe List(2) { chosen(-1) }
    }

    test("a choice without end is refused") {
        val watched = WatchedGtk()

        shouldThrow<IllegalStateException> {
            watched.hears(RemoteEvent.Menu) {
                number(MENU).place()
                val _ = number(5_000)
            }
        }
    }

    test("the keyboard leaves the page") {
        val watched = WatchedGtk()
        val leaving = async(start = CoroutineStart.UNDISPATCHED) { watched.view.exits.first() }

        watched.hears(RemoteEvent.Left) { val _ = flag(true) }

        leaving.await() shouldBe true
    }
})
