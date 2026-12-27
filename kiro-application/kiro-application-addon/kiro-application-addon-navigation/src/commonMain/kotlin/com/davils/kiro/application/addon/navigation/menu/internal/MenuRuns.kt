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

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.addon.navigation.internal.orderMarks
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MenuRuns(private val scope: CoroutineScope) {
    private val running: MutableStateFlow<Map<Pair<MenuTree, MenuEntry>, Job>> = MutableStateFlow(emptyMap())

    suspend fun run(tree: MenuTree, entry: MenuEntry, work: suspend () -> Boolean): Boolean {
        val key = tree to entry
        val hasSucceeded = MutableStateFlow(false)
        val job = scope.launch(context = orderMarks(), start = CoroutineStart.LAZY) { hasSucceeded.value = work() }
        val before = running.getAndUpdate { jobs -> jobs.takeIf { key in jobs } ?: (jobs + (key to job)) }
        if (key in before) {
            job.cancel()
            return false
        }
        val _ = job.invokeOnCompletion { _ -> running.update { jobs -> jobs - key } }
        job.join()
        return hasSucceeded.value
    }

    suspend fun finish(): Int {
        val jobs = running.value.values
        val _ = withTimeoutOrNull(GRACE) { jobs.joinAll() }
        val left = jobs.filter { job -> job.isActive }
        left.forEach { job -> job.cancel() }
        return left.size
    }

    override fun toString(): String = "MenuRuns(running=${running.value.size})"

    private companion object {
        val GRACE: Duration = 1.seconds
    }
}
