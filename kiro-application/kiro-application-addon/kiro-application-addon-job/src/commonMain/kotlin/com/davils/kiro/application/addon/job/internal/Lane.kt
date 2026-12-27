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

package com.davils.kiro.application.addon.job.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.JobsConfiguration
import com.davils.kron.core.JobEvent
import com.davils.kron.core.JobStore
import com.davils.kron.core.Scheduler
import com.davils.kron.core.logTo
import com.davils.kron.core.reportFailures
import com.davils.kron.core.scheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.TimeZone
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.kollect.core.health.HealthStatus as KollectStatus

internal class Lane private constructor(val scheduler: Scheduler, private val scope: CoroutineScope) {
    @Volatile
    private var isClosing: Boolean = false

    val isCut: Boolean get() = isClosing || !scope.isActive

    fun follow(block: suspend CoroutineScope.() -> Unit): Job = scope.launch(block = block)

    suspend fun health(): HealthStatus = when (scheduler.check().status) {
        KollectStatus.Up -> HealthStatus.Up
        KollectStatus.Degraded -> HealthStatus.Degraded
        KollectStatus.Down -> HealthStatus.Down
    }

    fun stop() {
        scheduler.stop()
    }

    suspend fun drain() {
        scheduler.drain()
    }

    suspend fun close() {
        isClosing = true
        withContext(NonCancellable) {
            scheduler.close()
            scope.cancel()
            val _ = withTimeoutOrNull(JOIN_GRACE) { scope.coroutineContext[Job]?.join() }
        }
    }

    companion object {
        private val JOIN_GRACE: Duration = 2.seconds

        const val VOLATILE: String = "kiro.jobs"

        const val EXCLUSIVE: String = "kiro.jobs.exclusive"

        const val PROBE: String = "kiro.jobs.probe"

        fun open(
            context: AddonContext,
            configuration: JobsConfiguration,
            zone: TimeZone,
            name: String,
            store: JobStore,
            onEvent: (JobEvent) -> Unit,
        ): Lane {
            val parent = context.scope.coroutineContext
            val scope = CoroutineScope(parent + SupervisorJob(parent[Job]))
            val opened = scheduler(scope) {
                this.name = name
                this.zone = zone
                this.store = store
                clock = context.clock
                timeSource = context.timeSource
                entropy = context.entropy
                parallelism = configuration.parallelism
                failureThreshold = configuration.failureThreshold
                maxJobs = configuration.maxJobs
                meters = context.meters
                events = context.events
                tracer = context.tracer
            }
            val _ = opened.logTo(context.logger, scope)
            val _ = opened.reportFailures(context.failures, scope)
            val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
                opened.events.collect { event -> onEvent(event) }
            }
            return Lane(opened, scope)
        }

        fun probe(context: AddonContext, configuration: JobsConfiguration, zone: TimeZone): Lane {
            val parent = context.scope.coroutineContext
            val scope = CoroutineScope(parent + SupervisorJob(parent[Job]))
            val probe = scheduler(scope) {
                this.name = PROBE
                this.zone = zone
                clock = context.clock
                timeSource = context.timeSource
                maxJobs = configuration.maxJobs
            }
            probe.stop()
            return Lane(probe, scope)
        }
    }
}
