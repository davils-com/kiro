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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.editorsWith
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val HOLDING: Duration = 1.seconds

private val Tray: WindowKind<NoController> = kindOf(id = "tray") {
    instances = WindowInstances.Single
    onLastClosed = LastWindowPolicy.KeepRunning
}

private val Single: WindowPlatform = object : WindowPlatform {
    override val isMultiWindow: Boolean get() = false

    override suspend fun openExternal(link: RouteLink): Boolean = false
}

private fun slowBehind(gate: Gate): Destination<FilesRoute, NoController> =
    screen(id = "slow", sample = FilesRoute) { guard(gate) }

private fun kindFrom(id: String, start: Destination<FilesRoute, NoController>): WindowKind<*> =
    windowKind<NoController>(id = id) { start(start) }

private suspend fun Desk.asking(door: Door): Deferred<WindowCloseResult> {
    val window = router.open(Tray, PROJECT).shouldBeInstanceOf<WindowOpenResult.Opened>().window
    door.confirmation.value = window.pages.confirmation
    val closing = scope.async { router.close(window) }
    val _ = window.pages.confirmation.pending
        .first { request -> request != null }
    return closing
}

class ParallelOpeningTest : FunSpec({
    coroutineTestScope = true

    context("a window that asks whether it may be left") {
        test("holds back the windows of its own kind only") {
            val door = Door()
            desk(editorsWith(door)) {
                val closing = asking(door)
                val same = scope.async { router.open(Tray) }
                val other = scope.async { router.open(kindOf()) }
                testCoroutineScheduler.runCurrent()
                other.isCompleted shouldBe true
                other.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
                same.isCompleted shouldBe false
                window(Tray).pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
                same.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
            }
        }

        test("is waited for by a limited number of openings") {
            val door = Door()
            desk(editorsWith(door)) {
                val closing = asking(door)
                val first = scope.async { router.open(Tray) }
                val waiting = List(Limits.MAX_WAITING_OPENINGS) { scope.async { router.open(Tray) } }
                testCoroutineScheduler.runCurrent()
                router.open(Tray) shouldBeBusy true
                router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>()
                window(Tray).pages.confirmation.confirm()
                closing.await() shouldBe WindowCloseResult.Closed
                val opened = first.await().shouldBeInstanceOf<WindowOpenResult.Opened>().window
                waiting.forEach { result ->
                    result.await().shouldBeInstanceOf<WindowOpenResult.Focused>().window shouldBeSameInstanceAs opened
                }
                router.open(Tray) shouldBeBusy false
            }
        }
    }

    context("windows that open at the same time") {
        test("do not wait for a slow guard of another kind") {
            val gate = Gate()
            gate.pause.value = HOLDING
            val slow = slowBehind(gate)
            desk(slow) {
                val held = scope.async { router.open(kindFrom(id = "slow", start = slow)) }
                testCoroutineScheduler.runCurrent()
                val other = scope.async { router.open(kindOf()) }
                testCoroutineScheduler.runCurrent()
                other.isCompleted shouldBe true
                other.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
                held.isCompleted shouldBe false
                held.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
            }
        }

        test("wait for each other where there is one window only") {
            val gate = Gate()
            gate.pause.value = HOLDING
            val slow = slowBehind(gate)
            desk(slow, options = DeskOptions(platform = Single)) {
                val held = scope.async { router.open(kindFrom(id = "slow", start = slow)) }
                testCoroutineScheduler.runCurrent()
                val other = scope.async { router.open(kindOf()) }
                testCoroutineScheduler.runCurrent()
                other.isCompleted shouldBe false
                val window = held.await().shouldBeInstanceOf<WindowOpenResult.Opened>().window
                val _ = other.await()
                windows shouldBe listOf(window)
            }
        }

        test("never exceed the limit of windows") {
            val gate = Gate()
            gate.pause.value = HOLDING
            val slow = slowBehind(gate)
            desk(slow) {
                repeat(Limits.MAX_WINDOWS - 1) { router.open(kindOf()).isSuccess shouldBe true }
                val last = scope.async { router.open(kindFrom(id = "last", start = slow)) }
                testCoroutineScheduler.runCurrent()
                router.open(kindFrom(id = "over", start = slow)) shouldBe WindowOpenResult.LimitReached
                last.await().shouldBeInstanceOf<WindowOpenResult.Opened>()
                windows.size shouldBe Limits.MAX_WINDOWS
            }
        }
    }
})

private fun Desk.window(kind: WindowKind<*>): WindowHandle = windows.single { window -> window.kind == kind }

private infix fun WindowOpenResult.shouldBeBusy(isBusy: Boolean) {
    val refused = this as? WindowOpenResult.Refused
    (refused?.navigation == NavigationResult.Busy) shouldBe isBusy
}
