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

package com.davils.kiro.application.addon.navigation

import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.MemoryStore
import com.davils.kiro.application.addon.navigation.fixture.ProjectRoute
import com.davils.kiro.application.addon.navigation.fixture.ReportsRoute
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.Sidebar
import com.davils.kiro.application.addon.navigation.fixture.Tab
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration.Companion.seconds

private const val MAIN: String = "main"

private val Main = windowKind<NoController>(id = MAIN) { start(Home) }

private fun configured(block: NavigationBuilder.() -> Unit): NavigationConfiguration {
    val builder = NavigationBuilder()
    builder.block()
    return builder.build()
}

class NavigationConfigurationTest : FunSpec({
    context("a navigation") {
        test("keeps what it was given") {
            val store = MemoryStore()
            val tab = Tab()
            val extra = menu(Sidebar) { item(Lock) }
            val configuration = configured {
                windows(Main)
                destinations(Home, Lock)
                fallback(Lock, FilesRoute)
                menu(Sidebar) { item(Home) }
                menus(extra)
                snapshots(store)
                timeouts { this.store = 1.seconds }
                platform = tab
                overflow = StackOverflow.DropOldest
                redirectWhen(MutableStateFlow(false), FilesRoute)
            }
            configuration.kinds shouldBe listOf(Main)
            configuration.menus.size shouldBe 2
            configuration.store shouldBe store
            configuration.timeouts.store shouldBe 1.seconds
            configuration.platform shouldBe tab
            configuration.overflow shouldBe StackOverflow.DropOldest
            configured { windows(Main) }.overflow shouldBe StackOverflow.Refuse
            configuration.toString() shouldBe "NavigationConfiguration(kinds=1, destinations=2, menus=2, store=true)"
        }

        test("needs a window kind and every kind once") {
            codesOf { configured { destinations(Home) } } shouldBe setOf(ViolationCodes.MISSING_WINDOW_KIND)
            codesOf {
                configured {
                    windows(Main, windowKind<NoController>(id = MAIN) { start(Home) })
                    destinations(Home)
                }
            } shouldBe setOf(ViolationCodes.DUPLICATE_KIND)
        }

        test("declares every destination, route class and path shape once") {
            val named = destination<ProjectRoute, NoController>(id = "servers.named", path = "servers/{name}") {
                content { _ -> }
                val name = parameter(name = "name", type = ParameterTypes.Text)
                encode { project -> set(name, project.name) }
                decode { ProjectRoute(name = get(name)) }
            }
            codesOf {
                configured {
                    windows(Main)
                    destinations(Home, ServerPage, named)
                }
            } shouldBe setOf(ViolationCodes.DUPLICATE_PATH)
            codesOf {
                configured {
                    windows(Main)
                    destinations(Home, Home)
                }
            } shouldBe setOf(ViolationCodes.DUPLICATE_DESTINATION, ViolationCodes.DUPLICATE_PATH)
        }

        test("checks its fallback, its redirects and its menus") {
            val admins = screen<TabsRoute, NoController>(id = "admins", sample = TabsRoute) { requires("admin") }
            codesOf {
                configured {
                    windows(Main)
                    destinations(Home, admins)
                    fallback(admins, TabsRoute)
                }
            } shouldBe setOf(ViolationCodes.FALLBACK_REQUIRES_ROLE)
            codesOf {
                configured {
                    windows(Main)
                    destinations(Home)
                    redirectWhen(MutableStateFlow(true), ReportsRoute)
                }
            } shouldBe setOf(ViolationCodes.CONDITION_TARGET_UNKNOWN)
            codesOf {
                configured {
                    windows(Main)
                    destinations(Home)
                    menu(Sidebar) { group(label = " ") { item(Home) } }
                }
            } shouldBe setOf(ViolationCodes.INVALID_LABEL)
        }
    }
})
