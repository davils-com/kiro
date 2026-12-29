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

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.testing.RecordingLogger
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.MemoryStore
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.Switch
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.hosted
import com.davils.kiro.application.addon.navigation.fixture.router
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

private const val SECRET: String = "s3cr3t"

private const val HOSTILE_COUNT: Int = 9

private val Main = windowKind<NoController>(id = "main") {
    start(Home)
    instances = WindowInstances.Single
    onLastClosed = LastWindowPolicy.KeepRunning
}

private val HOSTILE: List<String> = listOf(
    "",
    "servers/1",
    "/servers/../etc",
    "/servers/%2F1",
    "/servers/1#$SECRET",
    "/servers/\u0000$SECRET",
    "/servers/%ZZ",
    "/" + "a/".repeat(n = 200),
    "/servers/1?x=1&x=2",
)

private fun serversGuardedBy(guard: RouteGuard): Destination<ServerRoute, NoController> =
    destination(id = "servers.detail", path = "servers/{id}") {
        content { _ -> }
        val id = parameter(name = "id", type = ParameterTypes.Long)
        encode { server -> set(id, server.id) }
        decode { ServerRoute(id = get(id)) }
        guard(guard)
    }

private fun WindowHandle.depth(): Int = pages.stack.value.entries.size

private suspend fun started(
    scope: CoroutineScope,
    store: MemoryStore,
    servers: Destination<ServerRoute, NoController> = ServerPage,
    logger: RecordingLogger = RecordingLogger(),
): Host {
    val host = testHost(scope) {
        this.logger = logger
        install(Navigation) {
            windows(Main)
            destinations(Home, servers)
            snapshots(store)
        }
    }
    host.start().failureOrNull() shouldBe null
    return host
}

class NavigationStateTest : FunSpec({
    context("windows, links and snapshots on a host") {
        test("focuses the one window of a single-instance kind and navigates it") {
            hosted { scope ->
                val host = started(scope = scope, store = MemoryStore())
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                val result = router.windows.open(Main, ServerRoute(id = 3))
                result.shouldBeInstanceOf<WindowOpenResult.Focused>().window shouldBe window
                window.pages.stack.value.top
                    ?.route shouldBe ServerRoute(id = 3)
                router.windows.focused.value shouldBe window
                val _ = host.stop()
            }
        }

        test("refuses hostile links and shows nothing of them in the logs") {
            hosted { scope ->
                val logger = RecordingLogger()
                val host = started(scope = scope, store = MemoryStore(), logger = logger)
                val router = host.router
                val window = router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                val results = HOSTILE.map { text -> router.links.open(text) }
                results.count { result -> result is LinkResult.Rejected } shouldBe HOSTILE_COUNT
                window.depth() shouldBe 1
                router.links.open("/servers/4").isSuccess shouldBe true
                window.pages.stack.value.top
                    ?.route shouldBe ServerRoute(id = 4)
                logger.records.joinToString { record -> record.message + record.fields } shouldNotContain SECRET
                val _ = host.stop()
            }
        }

        test("keeps a snapshot when it stops and restores it when the host started") {
            hosted { scope ->
                val store = MemoryStore()
                val first = started(scope = scope, store = store)
                val window = first.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(ServerPage, ServerRoute(id = 5)).isSuccess shouldBe true
                val _ = first.stop()
                val saved = store.text.value.orEmpty()
                saved.lineSequence().first() shouldBe "kiro-navigation 3"
                val second = started(scope = scope, store = store)
                val restored = second.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                restored.pages.stack.value.entries
                    .map { entry -> entry.route } shouldBe listOf(
                    HomeRoute,
                    ServerRoute(id = 5),
                )
                second.router.save() shouldBe true
                val _ = second.stop()
            }
        }

        test("keeps the window the user closed last when no window is open as it stops") {
            hosted { scope ->
                val store = MemoryStore()
                val first = started(scope = scope, store = store)
                val windows = first.router.windows
                val window = windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(ServerPage, ServerRoute(id = 7)).isSuccess shouldBe true
                windows.close(window) shouldBe WindowCloseResult.Closed
                first.router.snapshot().windows shouldBe emptyList()
                val _ = first.stop()
                val saved = store.text.value.orEmpty()
                saved.lines().takeLast(2) shouldBe listOf("link /", "link /servers/7")
                val second = started(scope = scope, store = store)
                val restored = second.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                restored.pages.stack.value.entries
                    .map { entry -> entry.route } shouldBe listOf(HomeRoute, ServerRoute(id = 7))
                val _ = second.stop()
            }
        }

        test("restores the part of a snapshot that the guards still admit") {
            hosted { scope ->
                val opened = MutableStateFlow(true)
                val store = MemoryStore()
                val servers = serversGuardedBy(Switch(opened))
                val first = started(scope = scope, store = store, servers = servers)
                val window = first.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(servers, ServerRoute(id = 6)).isSuccess shouldBe true
                val _ = first.stop()
                opened.value = false
                val second = started(scope = scope, store = store, servers = servers)
                val restored = second.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                restored.pages.stack.value.entries
                    .map { entry -> entry.route } shouldBe listOf(HomeRoute)
                val _ = second.stop()
            }
        }

        test("opens the first kind when the snapshot is corrupt, too large or the store fails") {
            val inputs = mapOf(
                MemoryStore("kiro-navigation 9") to true,
                MemoryStore("garbage\u0000") to true,
                MemoryStore("x".repeat(n = Limits.MAX_SNAPSHOT_BYTES + 1)) to true,
                MemoryStore(failure = IllegalStateException(SECRET)) to false,
            )
            inputs.forEach { (store, isSaving) ->
                hosted { scope ->
                    val logger = RecordingLogger()
                    val host = started(scope = scope, store = store, logger = logger)
                    val router = host.router
                    val window = router.windows.windows
                        .awaiting { found -> found.size == 1 }
                        .single()
                    window.pages.stack.value.top
                        ?.route shouldBe HomeRoute
                    router.save() shouldBe isSaving
                    logger.records.joinToString { record -> record.message + record.fields } shouldNotContain SECRET
                    val _ = host.stop()
                }
            }
        }

        test("keeps the stored windows when the start of the application fails") {
            hosted { scope ->
                val store = MemoryStore()
                val first = started(scope = scope, store = store)
                val window = first.router.windows.windows
                    .awaiting { found -> found.size == 1 }
                    .single()
                window.pages.navigate(ServerPage, ServerRoute(id = 8)).isSuccess shouldBe true
                val _ = first.stop()
                val saved = store.text.value
                val refusing = createAddon(id = "test.refusing") { start { error("not now") } }
                val second = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home, ServerPage)
                        snapshots(store)
                    }
                    install(refusing)
                }
                val failure = second.start().failureOrNull()
                val _ = failure.shouldNotBeNull()
                val _ = second.stop()
                store.text.value shouldBe saved
            }
        }

        test("saves nothing without a store") {
            hosted { scope ->
                val host = testHost(scope) {
                    install(Navigation) {
                        windows(Main)
                        destinations(Home, ServerPage)
                    }
                }
                host.start().failureOrNull() shouldBe null
                val router = host.router
                val _ = router.windows.windows.awaiting { found -> found.size == 1 }
                router.save() shouldBe false
                router.snapshot().windows.size shouldBe 1
                val _ = host.stop()
            }
        }
    }
})
