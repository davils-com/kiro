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

package com.davils.kiro.application.addon.job.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.kiro.application.addon.job.Jobs
import com.davils.kiro.application.addon.job.internal.JobsOverlay
import com.davils.kiro.application.addon.job.internal.JobsOverlays
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnPlaintextSecret
import com.davils.konfig.core.policy.OnUnknown
import com.davils.konfig.core.validated
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

internal val jobsConfiguration: ConfigDefinition<JobsSettings> = configuration("jobs") {
    policies {
        onUnknown = OnUnknown.Fail
        onPlaintextSecret = OnPlaintextSecret.Refuse
    }
    validated()
}

internal class JobsConnector(environmentPrefix: String?) : ConfigConnector {
    private val overlay: JobsOverlay = JobsOverlay()

    override val name: String get() = "jobs"

    override val configurations: List<ConfigDeclaration<*>> =
        listOf(configurationOf(jobsConfiguration) { this.environmentPrefix = environmentPrefix })

    override val isApplied: Boolean get() = overlay.applied.value

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        val _ = requires(Jobs)
        extend(JobsOverlays, overlay)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        val settings = configs.await(jobsConfiguration)
        overlay.overrides.value = settings.value.value.toOverrides()
        val _ = context.scope.launch(start = CoroutineStart.UNDISPATCHED) {
            settings.value.collect { next -> overlay.overrides.value = next.toOverrides() }
        }
    }
}
