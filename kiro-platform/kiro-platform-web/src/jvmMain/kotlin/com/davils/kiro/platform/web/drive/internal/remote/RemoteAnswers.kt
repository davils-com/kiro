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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CompletableDeferred
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

internal class RemoteAnswers {
    private val last = AtomicInteger()
    private val scripts = ConcurrentHashMap<Int, CompletableDeferred<Outcome<String, WebFailure>>>()
    private val searches = ConcurrentHashMap<Int, CompletableDeferred<Boolean>>()

    suspend fun script(onStart: (Int) -> Unit): Outcome<String, WebFailure> {
        val answer = CompletableDeferred<Outcome<String, WebFailure>>()
        return awaited(waiting = scripts, answer = answer, onStart = onStart)
    }

    suspend fun search(onStart: (Int) -> Unit): Boolean =
        awaited(waiting = searches, answer = CompletableDeferred(), onStart = onStart)

    fun onScript(id: Int, answer: Outcome<String, WebFailure>) {
        val _ = scripts[id]?.complete(answer)
    }

    fun onSearch(id: Int, isFound: Boolean) {
        val _ = searches[id]?.complete(isFound)
    }

    fun onGone() {
        val failure = Outcome.Failure(WebFailure(WebFailureReason.Crashed))
        scripts.values.forEach { answer -> val _ = answer.complete(failure) }
        searches.values.forEach { answer -> val _ = answer.complete(false) }
    }

    private suspend fun <T> awaited(
        waiting: MutableMap<Int, CompletableDeferred<T>>,
        answer: CompletableDeferred<T>,
        onStart: (Int) -> Unit,
    ): T {
        val id = last.incrementAndGet()
        waiting[id] = answer
        return try {
            onStart(id)
            answer.await()
        } finally {
            waiting.remove(id)
        }
    }
}
