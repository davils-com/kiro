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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kaddon.core.Host
import com.davils.kaddon.testing.RecordingLogger
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.knot.failure.UnexpectedFailure
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal suspend fun failureScene(
    kind: WindowKind<*>,
    configure: NavigationBuilder.() -> Unit,
    block: suspend FailureScene.() -> Unit,
) {
    hosted { scope ->
        val logger = RecordingLogger()
        val host = testHost(scope) {
            this.logger = logger
            install(Navigation) {
                windows(kind)
                configure()
            }
        }
        val scene = FailureScene(host = host, logger = logger, reported = reportedIn(scope, host))
        host.start().failureOrNull() shouldBe null
        val windows = host.router.windows
        val _ = windows.windows.awaiting { found -> found.isNotEmpty() }
        scene.block()
        val _ = host.stop()
        scene.text() shouldNotContain "s3cr3t"
    }
}

private fun reportedIn(scope: CoroutineScope, host: Host): StateFlow<List<UnexpectedFailure>> {
    val reported = MutableStateFlow<List<UnexpectedFailure>>(emptyList())
    val handler = host.failures
    val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
        handler.failures.collect { failure -> reported.update { found -> found + failure } }
    }
    return reported
}
