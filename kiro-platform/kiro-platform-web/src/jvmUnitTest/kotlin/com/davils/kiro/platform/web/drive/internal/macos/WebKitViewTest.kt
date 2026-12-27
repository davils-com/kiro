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
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.isMac
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.MemorySegment

private const val SIDE: Double = 40.0

private const val INSIDE: Double = 10.0

private val place: ViewBounds = ViewBounds(left = 0.0, top = 0.0, width = SIDE, height = SIDE)

private suspend fun retained(create: () -> MemorySegment): MemorySegment =
    MainThread.run { ObjectiveC.ask(create(), "retain") }

private fun useAll(view: WebKitView) {
    view.place(bounds = place, clip = place)
    view.reach(true)
    view.replay()
    view.focus(true)
    view.detach()
}

class WebKitViewTest : FunSpec({
    test("a view whose page is closed touches nothing any more").config(enabled = isMac && isEngineTest) {
        val parent = retained { WebKit.create("NSView") }
        val web = retained { WebKit.create("NSView") }
        val container = retained(WebKitContainer::create)
        val view = MainThread.run { WebKitView(web = web, container = container, observer = parent) }

        MainThread.run(action = view::close)
        MainThread.run {
            ObjectiveC.tell(container, "setFrameSize:", SIDE, SIDE)
            ObjectiveC.tell(parent, "addSubview:", container)
        }
        useAll(view)

        MainThread.run { ObjectiveC.ask(container, "superview").address() } shouldBe parent.address()
        MainThread.run { ObjectiveC.ask(container, "hitTest:", INSIDE, INSIDE).address() } shouldBe 0L
    }
})
