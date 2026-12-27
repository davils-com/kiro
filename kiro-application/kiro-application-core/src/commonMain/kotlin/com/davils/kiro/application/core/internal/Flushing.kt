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

import com.davils.kiro.application.core.stage.ApplicationStage
import com.davils.knot.shutdown.Shutdown
import com.davils.knot.shutdown.ShutdownEvent
import com.davils.knot.shutdown.ShutdownPhase
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

@OptIn(DavilsInternal::class)
internal class Flushing(private val shutdown: Shutdown, own: Set<String>) {
    private val last: Set<String> = own + ApplicationStage.FILES + ApplicationStage.INSTANCE
    private val pending: MutableStateFlow<Set<String>?> = MutableStateFlow(null)

    suspend fun follow() {
        shutdown.eventFlow.collect { event ->
            when (event) {
                is ShutdownEvent.PhaseStarted -> begun(event)

                is ShutdownEvent.TaskConcluded -> ended(event)

                is ShutdownEvent.Initiated,
                is ShutdownEvent.PhaseCompleted,
                is ShutdownEvent.Terminated,
                is ShutdownEvent.Escalated,
                -> Unit
            }
        }
    }

    suspend fun awaitOthers(limit: Duration) {
        val _ = withTimeoutOrNull(limit) { pending.first { names -> names != null && last.containsAll(names) } }
    }

    private fun ended(event: ShutdownEvent.TaskConcluded) {
        pending.update { names -> names?.minus(event.task.name.value) }
    }

    private fun begun(event: ShutdownEvent.PhaseStarted) {
        if (event.phase == ShutdownPhase.Flush) pending.value = event.tasks.toSet()
    }
}
