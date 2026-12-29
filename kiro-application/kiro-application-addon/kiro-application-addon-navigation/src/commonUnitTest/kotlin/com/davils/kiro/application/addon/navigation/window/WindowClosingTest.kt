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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async

private suspend fun Desk.opened(kind: WindowKind<*>): WindowHandle =
    router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window

private suspend fun WindowHandle.asked() {
    val pending = pages.confirmation.pending
    val _ = pending.awaiting { request -> request != null }
}

private fun closing(id: String, closing: WindowClosing): WindowKind<NoController> =
    kindOf(id = id) { this.closing = closing }

private val Tool: WindowKind<NoController> = kindOf(id = "tool")

class WindowClosingTest : FunSpec({
    coroutineTestScope = true

    context("the closing of a window") {
        test("leaves the other windows open by default") {
            Tool.closing shouldBe WindowClosing.Alone
            desk {
                val first = opened(Tool)
                val second = opened(Tool)
                router.close(first) shouldBe WindowCloseResult.Closed
                windows shouldBe listOf(second)
            }
        }

        test("takes the windows along that were opened from it, and theirs") {
            val main = closing(id = "main", closing = WindowClosing.Children)
            desk(options = DeskOptions(main = main)) {
                val other = opened(main)
                val first = opened(main)
                val child = opened(Tool)
                val grandchild = opened(Tool)
                child.parent shouldBe first.id
                grandchild.parent shouldBe child.id
                router.close(first) shouldBe WindowCloseResult.Closed
                windows shouldBe listOf(other)
            }
        }

        test("takes every window along, whatever opened it") {
            val main = closing(id = "main", closing = WindowClosing.All)
            desk(options = DeskOptions(main = main)) {
                val _ = opened(Tool)
                val first = opened(main)
                val _ = opened(Tool)
                router.close(first) shouldBe WindowCloseResult.Closed
                windows shouldBe emptyList()
            }
        }

        test("asks all of them first and keeps all of them open when one has to stay") {
            val door = Door()
            val editor = screen(id = "editor", sample = PROJECT) { controller { _ -> Editor(door) } }
            val main = closing(id = "main", closing = WindowClosing.All)
            desk(editor, options = DeskOptions(main = main)) {
                val first = opened(main)
                val asking = opened(Tool)
                asking.pages.navigate(editor, PROJECT).isSuccess shouldBe true
                door.confirmation.value = asking.pages.confirmation
                val staying = scope.async { router.close(first) }
                asking.asked()
                windows shouldBe listOf(first, asking)
                asking.pages.confirmation.cancel()
                staying.await().shouldBeInstanceOf<WindowCloseResult.Refused>()
                windows.map { window -> window.state.value } shouldBe listOf(WindowState.Open, WindowState.Open)
                val leaving = scope.async { router.close(first) }
                asking.asked()
                asking.pages.confirmation.confirm()
                leaving.await() shouldBe WindowCloseResult.Closed
                windows shouldBe emptyList()
            }
        }
    }
})
