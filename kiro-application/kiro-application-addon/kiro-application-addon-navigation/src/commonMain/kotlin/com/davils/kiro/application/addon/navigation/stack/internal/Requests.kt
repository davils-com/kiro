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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class Requests(private val principal: StateFlow<Principal?>, private val onSuccess: suspend () -> Unit) {
    private val queue: RequestQueue = RequestQueue()
    private val settled: MutableStateFlow<Long> = MutableStateFlow(0L)

    val settles: StateFlow<Long> = settled.asStateFlow()

    suspend fun submit(work: suspend (Settlement) -> NavigationResult): NavigationResult {
        val requester = principal.value
        val result = queue.submit(isStale = { requester.isReplacedBy(principal.value) }, work = work)
        if (result.isSuccess) onSuccess()
        count()
        return result
    }

    suspend fun conditioned(work: suspend (Settlement) -> NavigationResult): NavigationResult {
        val result = queue.submit(work = work)
        if (result.isSuccess) onSuccess()
        return result
    }

    suspend fun forced(work: suspend (Settlement) -> NavigationResult): NavigationResult {
        val settlement = Settlement()
        queue.force { val _ = settlement.settle(work(settlement)) }
        return settlement.result ?: NavigationResult.Cancelled
    }

    suspend fun inOrder(work: suspend () -> Unit) {
        val _ = queue.submit { _ ->
            work()
            NavigationResult.NoHistory
        }
    }

    suspend fun force(work: suspend () -> Unit) {
        queue.force(work)
    }

    suspend fun close(work: suspend () -> Unit) {
        queue.close(work)
    }

    fun interrupt(answer: NavigationResult) {
        if (queue.interrupt(answer)) count()
    }

    fun interruptStale() {
        if (queue.interruptStale()) count()
    }

    fun count() {
        settled.update { count -> count + 1 }
    }

    override fun toString(): String = "Requests(settled=${settled.value})"
}
