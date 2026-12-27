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

package com.davils.kiro.application.core.internal

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kiro.application.core.activation.Activations
import com.davils.kiro.application.core.activation.ApplicationActivations
import com.davils.kiro.application.core.failure.ApplicationFailureSinks
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.core.logging.LoggingProvider
import com.davils.kiro.application.core.passphrase.ApplicationPassphrases
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.kiro.application.core.process.ApplicationProcesses
import com.davils.kiro.application.core.process.ProcessProvider
import com.davils.kiro.application.core.stage.ApplicationStage
import com.davils.kiro.application.core.translation.ApplicationTranslation
import com.davils.kiro.application.core.translation.ApplicationTranslations
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.kiro.application.core.ui.ApplicationInterfaces
import com.davils.knot.failure.sink.FailureSink
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(DavilsInternal::class)
internal class ApplicationPoints(launch: Activation) : PassphrasePrompt, Activations, ApplicationStage {
    private val hub: ActivationHub = ActivationHub(launch)
    private val host: MutableStateFlow<Host?> = MutableStateFlow(null)
    private var declaredLoggings: Extensions<LoggingProvider>? = null
    private var declaredProcesses: Extensions<ProcessProvider>? = null
    private var declaredSinks: Extensions<FailureSink>? = null
    private var declaredTranslations: Extensions<ApplicationTranslation>? = null
    private var declaredInterfaces: Extensions<ApplicationInterface>? = null
    private var declaredPassphrases: Extensions<PassphrasePrompt>? = null

    val loggings: Extensions<LoggingProvider> get() = checkNotNull(declaredLoggings) { UNDECLARED }

    val processes: Extensions<ProcessProvider> get() = checkNotNull(declaredProcesses) { UNDECLARED }

    val sinks: Extensions<FailureSink> get() = checkNotNull(declaredSinks) { UNDECLARED }

    val translations: Extensions<ApplicationTranslation> get() = checkNotNull(declaredTranslations) { UNDECLARED }

    val interfaces: Extensions<ApplicationInterface> get() = checkNotNull(declaredInterfaces) { UNDECLARED }

    val addon: Addon<UnconfiguredBuilder, Unconfigured, ApplicationPoints> = createAddon(id = ApplicationStage.ADDON) {
        declaredLoggings = declare(ApplicationLoggings)
        declaredProcesses = declare(ApplicationProcesses)
        declaredSinks = declare(ApplicationFailureSinks)
        declaredTranslations = declare(ApplicationTranslations)
        declaredInterfaces = declare(ApplicationInterfaces)
        declaredPassphrases = declare(ApplicationPassphrases)
        val activations = declare(ApplicationActivations)
        start {
            hub.open(handlers = activations, failures = failures, scope = scope)
            this@ApplicationPoints
        }
        stop { hub.close() }
    }

    override val launch: Activation get() = hub.launch

    override val isStarting: Boolean get() = host.value?.run { state.value } == HostState.Starting

    fun belongTo(described: Host) {
        host.value = described
    }

    override suspend fun activate(activation: Activation): ActivationResult = hub.activate(activation)

    override suspend fun ask(request: PassphraseRequest): PassphraseAnswer {
        val prompts = declaredPassphrases?.run { values.value }.orEmpty()
        val prompt = prompts.firstOrNull()?.value ?: return PassphraseAnswer.Unavailable
        return prompt.ask(request)
    }

    private companion object {
        const val UNDECLARED: String = "The points of an application are declared once its host is described"
    }
}
