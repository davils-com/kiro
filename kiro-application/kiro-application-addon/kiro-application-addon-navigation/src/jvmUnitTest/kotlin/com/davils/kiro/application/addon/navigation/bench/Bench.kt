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

package com.davils.kiro.application.addon.navigation.bench

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.SectionRouter
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.application.testing.testNavigation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

internal class Bench(
    val navigation: TestNavigation,
    val window: WindowHandle,
    val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) {
    val router: Router get() = navigation.router

    val pages: PageRouter get() = window.pages

    suspend fun <T> real(block: suspend Bench.() -> T): T = withContext(dispatcher) { block() }

    fun <T> async(block: suspend Bench.() -> T): Deferred<T> = scope.async { block() }

    suspend fun openServers(count: Long) {
        for (id in 1L..count) {
            val _ = real { pages.navigate(ServerPage, ServerRoute(id = id)) {} }
        }
    }

    fun sections(): SectionRouter {
        val entries = pages.stack.value.entries
        return checkNotNull(entries.last().sections)
    }

    fun routes(): List<Route> {
        val entries = pages.stack.value.entries
        return entries.map { entry -> entry.route }
    }
}

internal fun detachedScope(dispatcher: CoroutineDispatcher = Dispatchers.Default): CoroutineScope =
    CoroutineScope(SupervisorJob() + dispatcher)

internal val standardNavigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home, ServerPage, Picker, Drawer, Editor, Reports)
}

internal suspend fun <T> benched(
    navigation: NavigationBuilder.() -> Unit = standardNavigation,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    kind: WindowKind<*> = MainWindow,
    test: suspend (Bench) -> T,
): T {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        val bench = withContext(dispatcher) {
            val started = testNavigation(scope = scope, configure = navigation)
            val window = started.awaitWindow(kind)
            Bench(navigation = started, window = window, scope = scope, dispatcher = dispatcher)
        }
        val result = test(bench)
        val _ = withContext(dispatcher) { bench.navigation.stop() }
        return result
    } finally {
        scope.cancel()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun benchUiTest(
    navigation: NavigationBuilder.() -> Unit = standardNavigation,
    kind: WindowKind<*> = MainWindow,
    test: suspend ComposeUiTest.(Bench) -> Unit,
) {
    runComposeUiTest {
        benched(navigation = navigation, kind = kind) { bench -> test(bench) }
    }
}
