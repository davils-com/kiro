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

import com.davils.kaddon.core.pipeline.FailurePolicy
import com.davils.kaddon.core.pipeline.PipelineDefinition
import com.davils.kaddon.core.pipeline.PipelinePhase
import com.davils.kaddon.core.pipeline.pipelineDefinition
import com.davils.kiro.application.addon.navigation.guard.NavigationExchange
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.window.WindowExchange
import com.davils.kiro.application.addon.navigation.window.WindowRequest

/**
 * The pipelines of the addon [Navigation], which other addons intercept, such as to audit or to deny a navigation.
 *
 * A pipeline fails with [FailurePolicy.Propagate]: an interceptor that fails ends the navigation with
 * [com.davils.kiro.application.addon.navigation.stack.NavigationResult.Failed] in the stage `Pipeline`, and a run that
 * takes longer than [Timeouts.pipeline] ends with `TimedOut`.
 *
 * @since 1.0.0
 */
public object NavigationPipelines {
    /**
     * The phase that admits or denies, before anything changes.
     *
     * @since 1.0.0
     */
    public val ADMIT: PipelinePhase = PipelinePhase("admit")

    /**
     * The phase in which the addon [Navigation] navigates.
     *
     * @since 1.0.0
     */
    public val NAVIGATE: PipelinePhase = PipelinePhase("navigate")

    /**
     * The phase in which the addon [Navigation] opens the window.
     *
     * @since 1.0.0
     */
    public val OPEN: PipelinePhase = PipelinePhase("open")

    /**
     * The phase after the change, in which the result is known.
     *
     * @since 1.0.0
     */
    public val SETTLED: PipelinePhase = PipelinePhase("settled")

    /**
     * Every navigation of a page router that passed the route guards, `kiro.navigation.navigate`, with the phases
     * [ADMIT], [NAVIGATE] and [SETTLED].
     *
     * @since 1.0.0
     */
    public val NAVIGATION: PipelineDefinition<NavigationRequest, NavigationExchange> =
        pipelineDefinition(name = "kiro.navigation.navigate") {
            phase(ADMIT)
            phase(NAVIGATE)
            phase(SETTLED)
            failurePolicy = FailurePolicy.Propagate
        }

    /**
     * Every window about to open, `kiro.navigation.window`, with the phases [ADMIT], [OPEN] and [SETTLED].
     *
     * @since 1.0.0
     */
    public val WINDOW: PipelineDefinition<WindowRequest, WindowExchange> =
        pipelineDefinition(name = "kiro.navigation.window") {
            phase(ADMIT)
            phase(OPEN)
            phase(SETTLED)
            failurePolicy = FailurePolicy.Propagate
        }
}
