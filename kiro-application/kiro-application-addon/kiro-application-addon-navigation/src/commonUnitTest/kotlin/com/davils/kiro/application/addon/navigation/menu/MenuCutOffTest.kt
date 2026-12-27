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

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow

private val Sidebar: MenuKey = menuKey("sidebar")

private fun MenuTree.action(): MenuNode.Action = nodes.value.single().shouldBeInstanceOf<MenuNode.Action>()

class MenuCutOffTest : FunSpec({
    test("the log tells about an action that was cut off when the application stopped") {
        hosted { scope ->
            val logger = RecordingLogger()
            val started = MutableStateFlow(false)
            val main = kindOf()
            val host = testHost(scope) {
                this.logger = logger
                install(Navigation) {
                    windows(main)
                    destinations(Home, ServerPage)
                    menu(Sidebar) {
                        action(id = "app.sync", label = "Sync") { _ ->
                            started.value = true
                            awaitCancellation()
                        }
                    }
                }
            }
            host.start().failureOrNull() shouldBe null
            val window = host.router.windows.windows
                .awaiting { found -> found.size == 1 }
                .single()
            val tree = checkNotNull(host.router.menuOf(window = window, key = Sidebar))
            val running = scope.async { tree.run(tree.action()) }
            val _ = started.awaiting { isStarted -> isStarted }
            val _ = host.stop()
            running.await() shouldBe false
            logger.records.count { record -> "still ran" in record.message } shouldBe 1
        }
    }
})
