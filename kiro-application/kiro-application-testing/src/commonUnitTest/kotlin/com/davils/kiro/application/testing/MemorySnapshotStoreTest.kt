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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.testing.fixture.Home
import com.davils.kiro.application.testing.fixture.HomeRoute
import com.davils.kiro.application.testing.fixture.MainWindow
import com.davils.kiro.application.testing.fixture.ServerPage
import com.davils.kiro.application.testing.fixture.ServerRoute
import com.davils.kiro.application.testing.fixture.hosted
import com.davils.kiro.application.testing.fixture.routes
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val FIRST: String = "first"

private const val SECOND: String = "second"

class MemorySnapshotStoreTest : FunSpec({
    context("a memory snapshot store") {
        test("holds the snapshot it was given and counts its loads and saves") {
            val store = MemorySnapshotStore(text = FIRST)

            store.load() shouldBe FIRST
            store.save(SECOND)
            store.text.value shouldBe SECOND
            store.load() shouldBe SECOND
            store.loads.value shouldBe 2
            store.saves.value shouldBe 1
            store.toString() shouldBe "MemorySnapshotStore(loads=2, saves=1)"
        }

        test("fails the next load or save as scripted, without counting it") {
            val store = MemorySnapshotStore()
            store.failNext(IllegalStateException("load"))
            store.failNext(IllegalStateException("save"))

            shouldThrow<IllegalStateException> { store.load() }.message shouldBe "load"
            shouldThrow<IllegalStateException> { store.save("text") }.message shouldBe "save"
            store.load() shouldBe null
            store.loads.value shouldBe 1
            store.saves.value shouldBe 0
        }

        test("keeps the snapshot of a router and gives it back to the next one") {
            val store = MemorySnapshotStore()
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, ServerPage)
                    snapshots(store)
                }
                val window = navigation.awaitWindow(MainWindow)
                val result = window.pages.navigate(ServerPage, ServerRoute(id = 4)) {}
                result.isSuccess shouldBe true
                navigation.router.save() shouldBe true
                store.text.value shouldNotBe null
                val _ = navigation.stop()
            }
            hosted { scope ->
                val navigation = testNavigation(scope) {
                    windows(MainWindow)
                    destinations(Home, ServerPage)
                    snapshots(store)
                }
                val window = navigation.awaitWindow(MainWindow)
                window.routes() shouldBe listOf(HomeRoute, ServerRoute(id = 4))
                val _ = navigation.stop()
            }
        }
    }
})
