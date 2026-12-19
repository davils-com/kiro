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

package com.davils.kiro.application.addon.navigation.ui.internal

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.davils.kaddon.core.Host
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.host.WebWindow
import com.davils.kiro.application.addon.navigation.ui.BrowserInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull

internal class BrowserInterface(
    private val configuration: InterfaceConfiguration,
    private val browser: BrowserInterfaceConfiguration,
) : ApplicationInterface {
    override fun check(host: Host) = Unit

    override suspend fun run(application: Application): Outcome<ShutdownReport, StartFailure> {
        val refusal = application.start().failureOrNull()
        if (refusal != null) {
            val _ = application.stop()
            return Outcome.Failure(refusal)
        }
        val addons = application.host.addons
        addons.find(Navigation)?.let(::show)
        return Outcome.Success(application.shutdown.awaitTermination())
    }

    @OptIn(ExperimentalComposeUiApi::class)
    private fun show(router: Router) {
        ComposeViewport {
            val appearance by router.appearance.value.collectAsState()
            ThemeProvider(theme = configuration.themeFor(appearance)) {
                WebWindow(
                    router = router,
                    shell = remember {
                        ScaledShell(shell = configuration.shell(router), appearance = router.appearance)
                    },
                    modifier = browser.modifier,
                    basePath = browser.basePath,
                    title = configuration.title,
                    shortcuts = configuration.shortcuts,
                    leaveDialog = configuration.leaveDialog,
                )
            }
        }
    }
}
