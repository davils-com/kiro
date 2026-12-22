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

package com.davils.kiro.application.addon.navigation.host

import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.FakeBrowser
import com.davils.kiro.application.addon.navigation.fixture.HeldDispatcher
import com.davils.kiro.application.addon.navigation.fixture.Visit
import com.davils.kiro.application.addon.navigation.fixture.awaiting
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.linksOf
import com.davils.kiro.application.addon.navigation.host.internal.BrowserHistory
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.ContinuationInterceptor

internal class Browsing(
    val desk: Desk,
    val window: WindowHandle,
    val browser: FakeBrowser,
    val job: Job,
    val history: HeldDispatcher,
)

internal fun WindowHandle.routes(): List<Route> = pages.stack.value.entries
    .map { entry -> entry.route }

internal suspend fun browsing(
    url: String,
    vararg destinations: Destination<*, *>,
    marker: Int? = null,
    basePath: String = "",
    block: suspend Browsing.() -> Unit,
) {
    desk(*destinations) {
        val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
        val browser = FakeBrowser(url = url, marker = marker)
        val history = BrowserHistory(links = linksOf(kindOf()), window = window, browser = browser, basePath = basePath)
        val interceptor = checkNotNull(scope.coroutineContext[ContinuationInterceptor])
        val dispatcher = HeldDispatcher(interceptor as CoroutineDispatcher)
        val job = scope.launch(dispatcher) { history.run() }
        Browsing(desk = this, window = window, browser = browser, job = job, history = dispatcher).block()
        job.cancelAndJoin()
        browser.listening shouldBe 0
    }
}

internal suspend fun FakeBrowser.awaitVisits(vararg expected: Visit): List<Visit> =
    visits.awaiting { found -> found == expected.toList() }

internal suspend fun FakeBrowser.awaitStep(url: String, dispatcher: CoroutineDispatcher = Dispatchers.Default) {
    withContext(dispatcher) {
        val _ = visits.awaiting { found -> found.last().url == url }
    }
}
