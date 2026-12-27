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
import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.StartFailure
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext

internal class Launch(
    private val host: Host,
    private val log: ApplicationLog,
    private val fallback: CoroutineDispatcher = Dispatchers.Default,
) {
    suspend fun start(): Outcome<HostOutcome, StartFailure> {
        val source = HostDispatcher.sourceOf(context = currentCoroutineContext(), fallback = fallback)
        val limiting = HostDispatcher(source, isStarting = true) { host }
        val outcome = withContext(limiting) { host.start() }
        val isOverrun = (outcome as? Outcome.Failure)?.failure is StartFailure.TimedOut
        val isGivenUp = host.shutdown.isStarted && isOverrun
        if (!isGivenUp) return outcome
        log.startGivenUp()
        return Outcome.Failure(StartFailure.ShuttingDown)
    }
}
