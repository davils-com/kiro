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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Sidebar
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.menuAddonOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private val Main: WindowKind<NoController> = windowKind(id = "main") { start(Home) }

private const val EARLY: String = "test.a"
private const val LATE: String = "test.b"
private const val OWN: String = "app.own"

private fun HostBuilder.navigation(menuOrder: MenuOrder?) {
    install(Navigation) {
        windows(Main)
        destinations(Home)
        menuOrder?.let { order -> this.menuOrder = order }
        menu(Sidebar) { action(id = OWN, label = OWN) { _ -> } }
    }
}

private suspend fun Host.names(): List<String> {
    val open = router.windows.windows.awaiting { found -> found.size == 1 }
    val tree = checkNotNull(router.menuOf(open.single(), Sidebar))
    return tree.nodes.value.map { node -> (node as MenuNode.Action).name }
}

class MenuOrderTest : FunSpec({
    context("the entries of addons") {
        test("follow each other as the addons were installed") {
            hosted { scope ->
                val host = testHost(scope) {
                    navigation(menuOrder = null)
                    install(menuAddonOf(LATE))
                    install(menuAddonOf(EARLY))
                }
                host.start().failureOrNull() shouldBe null
                host.names() shouldContainExactly
                    listOf(OWN, "$LATE.first", "$LATE.second", "$EARLY.first", "$EARLY.second")
            }
        }

        test("follow each other by the ids of the addons, those with a lower order first") {
            hosted { scope ->
                val host = testHost(scope) {
                    navigation(menuOrder = MenuOrder.ById)
                    install(menuAddonOf(LATE))
                    install(menuAddonOf(EARLY))
                    install(menuAddonOf(id = "test.c", order = -1))
                }
                host.start().failureOrNull() shouldBe null
                host.names() shouldContainExactly listOf(
                    OWN,
                    "test.c.first",
                    "test.c.second",
                    "$EARLY.first",
                    "$EARLY.second",
                    "$LATE.first",
                    "$LATE.second",
                )
            }
        }
    }
})
