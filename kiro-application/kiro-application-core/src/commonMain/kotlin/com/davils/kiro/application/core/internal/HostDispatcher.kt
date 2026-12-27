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

@file:OptIn(InternalCoroutinesApi::class)

package com.davils.kiro.application.core.internal

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.TimeoutsBuilder
import com.davils.kaddon.core.addon.AddonState
import com.davils.knot.shutdown.ShutdownState
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Delay
import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.resume
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class HostDispatcher(
    private val source: CoroutineDispatcher,
    private val isStarting: Boolean,
    private val found: () -> Host?,
) : CoroutineDispatcher(), Delay {
    override fun isDispatchNeeded(context: CoroutineContext): Boolean = source.isDispatchNeeded(context)

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        source.dispatch(context, block)
    }

    override fun scheduleResumeAfterDelay(timeMillis: Long, continuation: CancellableContinuation<Unit>) {
        val waiting = timers(continuation.context).launch {
            delay(timeMillis.milliseconds)
            continuation.resume(Unit)
        }
        continuation.invokeOnCancellation { waiting.cancel() }
    }

    override fun invokeOnTimeout(timeMillis: Long, block: Runnable, context: CoroutineContext): DisposableHandle {
        val limit = timeMillis.milliseconds
        val share = shareOf(limit)
        val waiting = timers(context).launch {
            await(limit, share)
            block.run()
        }
        return DisposableHandle { waiting.cancel() }
    }

    override fun toString(): String = "HostDispatcher($source)"

    private fun shareOf(limit: Duration): Duration? {
        val host = found() ?: return null
        val states = host.handles.value.map { handle -> handle.state.value }
        val isStopping = AddonState.Stopping in states
        val isUnderWay = states.any { state -> state == AddonState.Starting || state == AddonState.Running }
        val isLaunching = isStarting && isUnderWay && !isStopping
        val quarter = host.shutdown.configuration.gracePeriod / STOP_SHARE
        val stop = quarter.takeIf { isStopping && limit == TimeoutsBuilder.DEFAULT_STOP }
        return Duration.ZERO.takeIf { isLaunching } ?: stop
    }

    private suspend fun await(limit: Duration, share: Duration?) {
        if (share == null) return delay(limit)
        val shutdown = checkNotNull(found()).shutdown
        val _ = withTimeoutOrNull(limit) {
            val _ = shutdown.state.first { state -> state != ShutdownState.Running }
            delay(share)
        }
    }

    private fun timers(context: CoroutineContext): CoroutineScope = CoroutineScope(context.minusKey(Job) + source)

    companion object {
        private const val STOP_SHARE: Int = 4

        fun sourceOf(context: CoroutineContext, fallback: CoroutineDispatcher): CoroutineDispatcher {
            val given = context[ContinuationInterceptor] as? CoroutineDispatcher
            return given ?: fallback
        }
    }
}
