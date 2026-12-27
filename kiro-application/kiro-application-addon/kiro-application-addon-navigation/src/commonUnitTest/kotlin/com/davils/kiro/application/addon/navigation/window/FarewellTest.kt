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
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Destination
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first

private fun editor(door: Door): Destination<ProjectRoute, Editor> =
    screen(id = "early", sample = PROJECT) { controller { _ -> Editor(door) } }

private fun files(door: Door): Destination<FilesRoute, Editor> =
    screen(id = "late", sample = FilesRoute) { controller { _ -> Editor(door) } }

private suspend fun Desk.shown(): WindowHandle =
    router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window

private suspend fun WindowHandle.asked() {
    val _ = pages.confirmation.pending.awaiting { request -> request != null }
}

class FarewellTest : FunSpec({
    coroutineTestScope = true

    context("closing every window") {
        test("asks a window again that changed while another one asked") {
            val early = Door()
            val late = Door()
            val first = editor(early)
            val second = files(late)
            desk(first, second) {
                val quiet = shown()
                val asking = shown()
                asking.pages.navigate(first, PROJECT).isSuccess shouldBe true
                early.confirmation.value = asking.pages.confirmation
                late.confirmation.value = quiet.pages.confirmation
                val closing = scope.async { router.closeAll(LeaveReason.Exit) }
                asking.asked()
                quiet.pages.navigate(second, FilesRoute).isSuccess shouldBe true
                asking.pages.confirmation.confirm()
                quiet.asked()
                early.requests.value.size shouldBe 1
                quiet.pages.confirmation.cancel()
                closing.await().shouldBeInstanceOf<WindowCloseResult.Refused>()
                windows shouldBe listOf(quiet, asking)
                windows.map { window -> window.state.value }.toSet() shouldBe setOf(WindowState.Open)
            }
        }

        test("asks a window that opened while another one asked, and closes it as well") {
            val early = Door()
            val late = Door()
            val first = editor(early)
            val second = files(late)
            desk(first, second) {
                val asking = shown()
                asking.pages.navigate(first, PROJECT).isSuccess shouldBe true
                early.confirmation.value = asking.pages.confirmation
                val closing = scope.async { router.closeAll(LeaveReason.Exit) }
                asking.asked()
                val fresh = shown()
                fresh.pages.navigate(second, FilesRoute).isSuccess shouldBe true
                late.confirmation.value = fresh.pages.confirmation
                asking.pages.confirmation.confirm()
                fresh.asked()
                closing.isCompleted shouldBe false
                fresh.pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
                windows shouldBe emptyList()
                early.requests.value.size shouldBe 1
                late.requests.value.size shouldBe 1
            }
        }

        test("brings the window that asks to the front") {
            val door = Door()
            val guarded = editor(door)
            desk(guarded) {
                val asking = shown()
                val front = shown()
                asking.pages.navigate(guarded, PROJECT).isSuccess shouldBe true
                front.pages.navigate(ServerPage, ServerRoute(id = 1)).isSuccess shouldBe true
                door.confirmation.value = asking.pages.confirmation
                router.focused.value shouldBeSameInstanceAs front
                val requested = scope.async { asking.focusRequests.first() }
                testCoroutineScheduler.runCurrent()
                val closing = scope.async { router.closeAll(LeaveReason.Exit) }
                asking.asked()
                testCoroutineScheduler.runCurrent()
                router.focused.value shouldBeSameInstanceAs asking
                requested.isCompleted shouldBe true
                asking.pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
            }
        }
    }
})
