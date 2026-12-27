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

package com.davils.kiro.application.core.patience

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Waits for foreign code only as long as it said it would, even where that code ignores that it was cancelled.
 *
 * `withTimeout` waits until the code it cancelled has ended, so a handler that blocks holds its caller up without a
 * limit. This one lets go of it: the code is cancelled and given [grace] to clean up, and then it is left to end on its
 * own. While it still runs, the next [wait] says at once that nothing came, so that such code does not pile up.
 *
 * Thread-safe.
 *
 * @param grace how long a cancelled call may take to clean up before it is left alone.
 * @constructor Waits for nothing yet.
 * @since 1.0.0
 */
@DavilsInternal
public class Patience(private val grace: Duration = 250.milliseconds) {
    private val left: MutableStateFlow<Job?> = MutableStateFlow(null)
    private val isBusy: Boolean get() = left.value?.isCompleted == false

    /**
     * Runs [work] in the context of the caller and waits for it no longer than [limit].
     *
     * @param T the type of the answer.
     * @param limit how long to wait.
     * @param work the foreign code.
     * @return what [work] returned or threw, a cancellation it threw by itself included, or `null` when it did not end
     * in time or an earlier call still runs.
     * @since 1.0.0
     */
    public suspend fun <T> wait(limit: Duration, work: suspend () -> T): Result<T>? {
        if (isBusy) return null
        val answer = CompletableDeferred<Result<T>>()
        val scope = CoroutineScope(currentCoroutineContext() + Job())
        val job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val _ = answer.complete(attempted { work() })
        }
        val _ = job.invokeOnCompletion { cause ->
            val _ = answer.complete(Result.failure(IllegalStateException("The call ended without an answer", cause)))
        }
        try {
            return withTimeoutOrNull(limit) { answer.await() }
        } finally {
            withContext(NonCancellable) { letGo(job) }
        }
    }

    /**
     * Returns whether a call it let go of still runs, for logs and debuggers.
     *
     * @since 1.0.0
     */
    override fun toString(): String = "Patience(isBusy=$isBusy)"

    private suspend fun letGo(job: Job) {
        if (job.isCompleted) return
        job.cancel()
        val _ = withTimeoutOrNull(grace) { job.join() }
        if (!job.isCompleted) left.value = job
    }
}
