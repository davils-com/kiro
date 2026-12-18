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

import com.davils.kaddon.core.HostBuilder
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kore.core.outcome.failureOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * Creates and starts a test host of `kaddon-testing` with the [Navigation] addon installed.
 *
 * The navigation takes [platform] as its window platform before [configure] runs, so [configure] may still choose
 * another. Every other addon the test needs, a logger or a tracer, is declared in [host].
 *
 * ```
 * val navigation = testNavigation(scope) {
 *     windows(MainWindow)
 *     destinations(Home, ServerPage)
 * }
 * val window = navigation.awaitWindow(MainWindow)
 * window.pages.navigate(ServerPage, Server(id = 3))
 * navigation.stop()
 * ```
 *
 * @param scope the scope the host runs in.
 * @param dispatcher the dispatcher of the host and of its addons.
 * @param platform the window platform of the navigation.
 * @param host describes the rest of the host.
 * @param configure describes the navigation.
 * @return the started host.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description of the host or of the
 *   navigation is invalid.
 * @throws IllegalStateException if the host did not start.
 * @since 1.0.0
 */
public suspend fun testNavigation(
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    platform: FakeWindowPlatform = FakeWindowPlatform(),
    host: HostBuilder.() -> Unit = {},
    configure: NavigationBuilder.() -> Unit,
): TestNavigation {
    val created = testHost(scope = scope, dispatcher = dispatcher) {
        install(Navigation) {
            this.platform = platform
            configure()
        }
        host()
    }
    val failure = created.start().failureOrNull() ?: return TestNavigation(host = created, platform = platform)
    error("The host did not start: $failure")
}
