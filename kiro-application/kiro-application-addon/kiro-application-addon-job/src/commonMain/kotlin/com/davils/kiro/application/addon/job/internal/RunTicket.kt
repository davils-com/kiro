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

import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

internal class RunTicket(blockade: SkipReason?) {
    private val standing: MutableStateFlow<Standing> = MutableStateFlow(Standing(blockade, excused = 0))
    private val cutting: MutableStateFlow<Boolean> = MutableStateFlow(false)

    fun block(reason: SkipReason?) {
        standing.update { current -> current.blockedBy(reason) }
    }

    fun excuseOne() {
        standing.update { current -> current.excused() }
    }

    fun cut() {
        block(SkipReason.Cancelled)
        cutting.value = true
    }

    fun admit(): SkipReason? = standing.getAndUpdate { current -> current.entered() }.refusal

    suspend fun isCompleted(block: suspend () -> Unit): Boolean = supervisorScope {
        val work = async(start = CoroutineStart.UNDISPATCHED) { attempted { block() } }
        val cutter = launch(start = CoroutineStart.UNDISPATCHED) {
            cutting.first { isCut -> isCut }
            work.cancel()
        }
        work.join()
        cutter.cancel()
        val isWithdrawn = work.isCancelled && cutting.value
        if (!isWithdrawn) work.await().getOrThrow()
        !isWithdrawn
    }

    private class Standing(private val reason: SkipReason?, private val excused: Int) {
        private val isExcused: Boolean get() = reason == SkipReason.Paused && excused > 0

        val refusal: SkipReason? get() = reason.takeUnless { isExcused }

        fun blockedBy(next: SkipReason?): Standing {
            val isFinal = reason == SkipReason.Cancelled || reason == SkipReason.ShuttingDown
            return this.takeIf { isFinal } ?: Standing(next, excused = 0)
        }

        fun excused(): Standing = Standing(reason, excused = excused + 1).takeIf { reason == SkipReason.Paused } ?: this

        fun entered(): Standing = Standing(reason, excused = excused - 1).takeIf { isExcused } ?: this
    }
}
