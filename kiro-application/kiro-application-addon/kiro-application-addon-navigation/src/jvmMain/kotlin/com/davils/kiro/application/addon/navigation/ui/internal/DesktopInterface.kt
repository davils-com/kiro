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

import androidx.compose.ui.window.awaitApplication
import com.davils.kaddon.core.Host
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.ui.ApplicationDialog
import com.davils.kiro.application.addon.navigation.ui.ApplicationPart
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.StartScreen
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.kiro.ui.window.application.DesktopEnvironment
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.validation.validateOrThrow

internal class DesktopInterface(
    private val configuration: InterfaceConfiguration,
    private val desktop: DesktopInterfaceConfiguration,
    private val main: WindowKind<*>,
    private val screens: Extensions<StartScreen>,
    private val parts: Extensions<ApplicationPart>,
    private val dialogs: Extensions<ApplicationDialog>,
    private val appearances: Extensions<AppearanceState>,
    private val activations: DesktopActivations = DesktopActivations(),
) : ApplicationInterface {
    override fun check(host: Host) {
        val extension = screens.values.value.firstOrNull() ?: return
        val handles = host.handles.value
        val installed = handles.map { handle -> handle.id }.toSet()
        val _ = NamedAddons(named = extension.value.addons, installed = installed).validateOrThrow("start screen")
    }

    override suspend fun run(application: Application): Outcome<ShutdownReport, StartFailure> {
        val identity = application.host.identity
        DesktopEnvironment.prepare(name = desktop.name ?: identity.name, platform = desktop.platform)
        val run = runOf(application)
        awaitApplication { with(run) { Content() } }
        run.answer()
        return run.outcome
    }

    fun runOf(application: Application): DesktopRun {
        val extension = screens.values.value.firstOrNull()
        return DesktopRun(
            application = application,
            configuration = configuration,
            desktop = desktop,
            main = main,
            screen = extension?.value,
            parts = parts,
            dialogs = dialogs,
            appearances = appearances,
            activations = activations,
        )
    }
}
