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

import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.MemoryPlace
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

private val KEPT: WindowGeometry = WindowGeometry(x = 40, y = 20, width = 900, height = 700)
private val WIDER: WindowGeometry = KEPT.copy(width = 1_100)

private fun sizedBy(store: WindowStore?): WindowKind<NoController> = kindOf {
    memory = WindowMemory.Size
    store { _ -> store }
}

class WindowStoreTest : FunSpec({
    coroutineTestScope = true

    context("a window whose size is kept") {
        test("opens with the kept size and saves it only once the user changed it") {
            val store = MemoryPlace(KEPT)
            val kind = sizedBy(store)
            desk(options = DeskOptions(main = kind)) {
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.geometry.value shouldBe KEPT
                val shrunk = KEPT.copy(x = 0, y = 0, width = 600)
                router.reportGeometry(window, shrunk) shouldBe true
                router.reportGeometry(window, shrunk.copy(x = 90)) shouldBe true
                delay(1.seconds)
                store.saves.value shouldBe emptyList()

                router.reportGeometry(window, WIDER) shouldBe true
                delay(1.seconds)
                store.saves.value shouldBe listOf(WIDER)
                router.reportGeometry(window, shrunk) shouldBe true
                delay(1.seconds)
                store.saves.value shouldBe listOf(WIDER, shrunk)
            }
        }

        test("saves a change once more when it closes, and whether it is maximized") {
            val store = MemoryPlace()
            val kind = sizedBy(store)
            val large = KEPT.copy(mode = WindowMode.Maximized)
            desk(options = DeskOptions(main = kind)) {
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.geometry.value shouldBe null
                router.reportGeometry(window, KEPT) shouldBe true
                router.reportGeometry(window, large) shouldBe true
                router.close(window) shouldBe WindowCloseResult.Closed
                store.saves.value shouldBe listOf(large)
            }
        }

        test("gives its size to the next one that kept none, also while it is open") {
            val kind = sizedBy(null)
            desk(options = DeskOptions(main = kind)) {
                val first = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                router.reportGeometry(first, WIDER) shouldBe true
                val second = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                second.geometry.value shouldBe WIDER
            }
        }
    }

    context("a store") {
        test("that fails keeps the window from nothing, and what it could not read is never replaced") {
            val store = MemoryPlace(KEPT)
            val kind = sizedBy(store)
            store.failure.value = IllegalStateException("broken")
            desk(options = DeskOptions(main = kind)) {
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                window.geometry.value shouldBe null
                log.failures.value.size shouldBe 1
                store.failure.value = null
                router.reportGeometry(window, KEPT) shouldBe true
                router.reportGeometry(window, WIDER) shouldBe true
                delay(1.seconds)
                store.saves.value shouldBe emptyList()
            }
        }

        test("that fails to save is reported and tried again with the next change") {
            val store = MemoryPlace(KEPT)
            val kind = sizedBy(store)
            desk(options = DeskOptions(main = kind)) {
                val window = router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                router.reportGeometry(window, KEPT) shouldBe true
                store.failure.value = IllegalStateException("full")
                router.reportGeometry(window, WIDER) shouldBe true
                delay(1.seconds)
                log.failures.value.size shouldBe 1
                store.failure.value = null
                router.close(window) shouldBe WindowCloseResult.Closed
                store.saves.value shouldBe listOf(WIDER)
            }
        }

        test("keeps the whole place of a kind that keeps it, and is never asked by one that forgets it") {
            val store = MemoryPlace(KEPT)
            val keeping = kindOf {
                memory = WindowMemory.Keep
                store { _ -> store }
            }
            val forgetting = kindOf(id = "forgetful") {
                memory = WindowMemory.Forget
                store { _ -> error("never asked") }
            }
            val moved = KEPT.copy(x = 400)
            desk(options = DeskOptions(main = keeping)) {
                val window = router.open(keeping).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                router.reportGeometry(window, KEPT) shouldBe true
                router.reportGeometry(window, moved) shouldBe true
                delay(1.seconds)
                store.saves.value shouldBe listOf(moved)
                val other = router.open(forgetting).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                other.geometry.value shouldBe null
                log.failures.value.size shouldBe 0
            }
        }
    }
})
