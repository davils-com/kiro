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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.MacWindow
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.isMac
import com.davils.kiro.platform.web.fixture.openedPage
import com.davils.kiro.platform.web.fixture.patience
import com.davils.kiro.platform.web.fixture.run
import com.davils.kiro.platform.web.fixture.shown
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewCommand
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.CountDownLatch

private const val SIDE: Double = 40.0

private const val INSIDE: Double = 10.0

private const val CROWD: Int = 2_000

private const val VIEW: String = "NSView"

private const val RESIZE: String = "setFrameSize:"

private const val ADD: String = "addSubview:"

private const val DRAGGED: String = "public.file-url"

private const val LISTENING: String = "<title>-</title><p>Text</p><script>" +
    "addEventListener('mousedown', () => { document.title += 'd' }); " +
    "addEventListener('mouseup', () => { document.title += 'u' })</script>"

private const val TYPING: String = "<title>-</title><p>Text</p><script>" +
    "addEventListener('keyup', () => { document.title += 'r' })</script>"

private val place: ViewBounds = ViewBounds(left = 0.0, top = 0.0, width = SIDE, height = SIDE)

private suspend fun retained(create: () -> MemorySegment): MemorySegment =
    MainThread.run { ObjectiveC.ask(create(), "retain") }

private fun useAll(view: WebKitView) {
    view.place(bounds = place, clip = place)
    view.reach(true)
    view.replay(0L)
    view.edit(ViewCommand.Copy)
    view.focus(true)
    view.detach()
}

class WebKitViewTest : FunSpec({
    test("a view whose page is closed touches nothing any more").config(enabled = isMac && isEngineTest) {
        val parent = retained { WebKit.create(VIEW) }
        val web = retained { WebKit.create(VIEW) }
        val container = retained(WebKitContainer::create)
        val view = MainThread.run { WebKitView(web = web, container = container, observer = parent) }

        MainThread.run(action = view::close)
        MainThread.run {
            ObjectiveC.tell(container, RESIZE, SIDE, SIDE)
            ObjectiveC.tell(parent, ADD, container)
        }
        useAll(view)

        MainThread.run { ObjectiveC.ask(container, "superview").address() } shouldBe parent.address()
        MainThread.run { ObjectiveC.ask(container, "hitTest:", INSIDE, INSIDE).address() } shouldBe 0L
    }

    test("nothing that is dragged finds a page, wherever the pointer is").config(enabled = isMac && isEngineTest) {
        val container = MainThread.run(action = WebKitContainer::create)
        val found = MainThread.run {
            val types = ObjectiveC.array(listOf(ObjectiveC.string(DRAGGED)))
            val inside = ObjectiveC.autoreleased(WebKit.create(VIEW))
            ObjectiveC.tell(inside, "registerForDraggedTypes:", types)
            ObjectiveC.tell(inside, RESIZE, SIDE, SIDE)
            ObjectiveC.tell(container, RESIZE, SIDE, SIDE)
            ObjectiveC.tell(container, ADD, inside)
            val wanted = ObjectiveC.ask(WebKit.type("NSSet"), "setWithArray:", types)
            Arena.ofConfined().use { arena ->
                val point = arena.allocateFrom(ValueLayout.JAVA_DOUBLE, INSIDE, INSIDE)
                listOf(false, true).map { isOpen ->
                    WebKitContainer.reach(container = container, isOpen = isOpen)
                    ObjectiveC.ask(container, "_hitTest:dragTypes:", point, wanted).address()
                }
            }
        }

        found shouldBe listOf(0L, 0L)
        MainThread.run { WebKitContainer.dispose(container) }
    }

    test("the view follows the application however much is waiting").config(enabled = isMac && isEngineTest) {
        val page = openedPage(WebOptions())
        val window = MacWindow.open()
        val view = window.viewOf(page)

        fun crowded(action: () -> Unit) {
            val gate = CountDownLatch(1)
            MainThread.insist(gate::await)
            repeat(CROWD) { MainThread.post {} }
            action()
            gate.countDown()
        }
        crowded {
            view.attach(window = window.handle, isBelow = false)
            view.place(bounds = place, clip = place)
        }
        window.heights() shouldBe listOf(SIDE)
        crowded(view::detach)
        window.heights() shouldBe emptyList()
        page.close()
        window.close()
    }

    test("a page gets the press the application gave it, in order").config(enabled = isMac && isEngineTest) {
        val page = openedPage(WebOptions())
        val window = MacWindow.open()
        val view = window.viewOf(page)
        page.shown(WebContent.Text(LISTENING))
        view.attach(window = window.handle, isBelow = false)
        view.place(bounds = window.right, clip = window.right)
        view.reach(true)

        val onPage = window.presses(MacWindow.RIGHT)
        val _ = window.presses(MacWindow.LEFT)
        view.replay(onPage)
        eventually(patience) { page.state.value.title shouldBe "-du" }

        val twice = List(2) { window.presses(MacWindow.RIGHT) }
        twice.forEach(view::replay)
        eventually(patience) { page.state.value.title shouldBe "-dududu" }

        val beside = window.presses(MacWindow.LEFT)
        view.replay(beside)
        page.run("await new Promise(done => setTimeout(done, 500)); return document.title", WebOrigin.Text) shouldBe
            "\"-dududu\""
        page.close()
        window.close()
    }

    test("a shortcut for editing works in the page that has the keyboard").config(enabled = isMac && isEngineTest) {
        val page = openedPage(WebOptions())
        val window = MacWindow.open()
        val view = window.viewOf(page)
        val selected = "return getSelection().toString()"
        page.shown(WebContent.Text(LISTENING))
        view.attach(window = window.handle, isBelow = false)
        view.place(bounds = window.right, clip = window.right)

        view.edit(ViewCommand.SelectAll)
        page.run(selected, WebOrigin.Text) shouldBe "\"\""
        view.focus(true)
        withTimeout(patience) { view.focus.first { isFocused -> isFocused } }
        view.edit(ViewCommand.SelectAll)
        eventually(patience) { page.run(selected, WebOrigin.Text) shouldBe "\"Text\"" }
        page.close()
        window.close()
    }

    test("a key let go in a page is let go for the application too").config(enabled = isMac && isEngineTest) {
        val page = openedPage(WebOptions())
        val window = MacWindow.open()
        val released = window.releases()
        val view = window.viewOf(page)
        page.shown(WebContent.Text(TYPING))
        view.attach(window = window.handle, isBelow = false)
        view.place(bounds = window.right, clip = window.right)
        view.focus(true)
        withTimeout(patience) { view.focus.first { isFocused -> isFocused } }

        window.letGo()

        released.get() shouldBe 1
        eventually(patience) { page.state.value.title shouldBe "-r" }
        page.close()
        window.close()
    }
})
