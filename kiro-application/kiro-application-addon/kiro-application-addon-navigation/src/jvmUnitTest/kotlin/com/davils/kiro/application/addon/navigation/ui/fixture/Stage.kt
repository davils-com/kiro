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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.ui.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import com.davils.kaddon.core.HostState
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.detachedScope
import com.davils.kiro.application.addon.navigation.host.RecordingHost
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceBuilder
import com.davils.kiro.application.addon.navigation.ui.internal.DesktopRun
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.application.LocalDesktopHandlers
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.testing.DesktopMock
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

internal class Stage(
    val application: Application,
    private val run: DesktopRun,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ApplicationScope {
    val windows: RecordingHost = RecordingHost()

    val desktop: DesktopMock = DesktopMock()

    val uncaught: UncaughtFailures = UncaughtFailures()

    @Volatile
    var hasExited: Boolean = false
        private set

    val router: Router get() = checkNotNull(application.host.addons.find(Navigation))

    val isRunning: Boolean get() = application.host.state.value == HostState.Running

    val outcome: String get() = run.outcome.toString()

    suspend fun <T> real(block: suspend Stage.() -> T): T = withContext(dispatcher) { block() }

    fun answer() {
        run.answer()
    }

    override fun exitApplication() {
        hasExited = true
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun Show() {
        CompositionLocalProvider(
            LocalWindowHost provides windows,
            LocalDesktopHandlers provides desktop,
            LocalWindowExceptionHandlerFactory provides uncaught,
        ) {
            with(run) { Content() }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun stageUiTest(describe: Scene.() -> Unit = {}, test: suspend ComposeUiTest.(Stage) -> Unit) {
    runComposeUiTest {
        val scope = detachedScope()
        try {
            val stage = stageOf(scope = scope, scene = Scene().apply(describe))
            setContent { stage.Show() }
            test(stage)
            val _ = stage.application.stop()
            waitUntil(timeoutMillis = WAIT) { stage.hasExited }
        } finally {
            scope.cancel()
        }
    }
}

private fun stageOf(scope: CoroutineScope, scene: Scene): Stage {
    val capturing = CapturingPlatform()
    val application = testApplication(scope) {
        val described = scene.application
        described()
        kaddon {
            install(Navigation) {
                val navigation = scene.navigation
                navigation()
                ui {
                    val shown = scene.ui
                    shown()
                    platform(
                        builder = DesktopInterfaceBuilder(),
                        block = {
                            platform = DesktopPlatform.Linux
                            val windows = scene.desktop
                            windows()
                        },
                        present = capturing::capture,
                    )
                }
            }
            val addons = scene.addons
            addons()
        }
    }
    return Stage(application = application, run = capturing.shown.runOf(application))
}
