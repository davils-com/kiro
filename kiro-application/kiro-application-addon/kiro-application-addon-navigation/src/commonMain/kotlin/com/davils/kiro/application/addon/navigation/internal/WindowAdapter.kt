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

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kaddon.core.pipeline.Pipeline
import com.davils.kaddon.core.pipeline.PipelineResult
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.window.WindowExchange
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRequest
import com.davils.kiro.application.addon.navigation.window.internal.WindowPipeline
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

internal class WindowAdapter(
    private val pipeline: Pipeline<WindowRequest, WindowExchange>,
    private val timeout: Duration,
    private val telemetry: Telemetry,
) : WindowPipeline {
    override suspend fun execute(request: WindowRequest, proceed: suspend () -> WindowOpenResult): WindowOpenResult {
        val exchange = WindowExchange(proceed)
        val span = telemetry.opening(request)
        val executed = withTimeoutOrNull(timeout) { pipeline.execute(request, exchange) }
        if (executed == null) telemetry.timedOut(pipeline.definition.name)
        val result = exchange.result ?: refusalOf(executed = executed, exchange = exchange)
        telemetry.opened(span = span, result = result)
        return result
    }

    override fun toString(): String = "WindowAdapter(${pipeline.definition.name})"

    private fun refusalOf(executed: PipelineResult<WindowRequest>?, exchange: WindowExchange): WindowOpenResult =
        when (executed) {
            null -> {
                WindowOpenResult.Refused(NavigationResult.TimedOut(NavigationStage.Pipeline))
            }

            is PipelineResult.Completed, is PipelineResult.Finished -> {
                WindowOpenResult.Denied(exchange.denial ?: Denial.INTERCEPTED)
            }

            is PipelineResult.Failed -> {
                WindowOpenResult.Refused(
                    NavigationResult.Failed(stage = NavigationStage.Pipeline, cause = PipelineFailure()),
                )
            }

            PipelineResult.TooDeep -> {
                WindowOpenResult.Refused(
                    NavigationResult.Failed(stage = NavigationStage.Pipeline, cause = PipelineFailure()),
                )
            }

            PipelineResult.Unavailable -> {
                WindowOpenResult.Refused(NavigationResult.Cancelled)
            }
        }
}
