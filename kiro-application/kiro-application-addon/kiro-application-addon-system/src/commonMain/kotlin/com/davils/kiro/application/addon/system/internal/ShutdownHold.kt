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

package com.davils.kiro.application.addon.system.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.system.Limits
import com.davils.kiro.application.addon.system.SystemEventKind
import com.davils.knot.shutdown.ShutdownReason
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val SHUTDOWN_SOURCE: String = "com.davils.kiro.system"

internal class ShutdownHold(private val context: AddonContext, private val rules: Rules) {
    private val scope: CoroutineScope =
        CoroutineScope(context.scope.coroutineContext.minusKey(Job) + SupervisorJob())

    fun take(release: () -> Unit): Boolean {
        val isFollowed = rules.current.isOn(SystemEventKind.Shutdown)
        if (isFollowed) drain(release)
        if (!isFollowed) {
            val _ = isolated(release)
        }
        return isFollowed
    }

    private fun drain(release: () -> Unit) {
        val _ = scope.launch {
            try {
                val _ = withTimeoutOrNull(Limits.SHUTDOWN_HOLD) {
                    context.shutdown.initiate(ShutdownReason.Requested(source = SHUTDOWN_SOURCE))
                }
            } finally {
                val _ = isolated(release)
            }
        }
    }

    fun whenOver(action: () -> Unit) {
        val job = scope.coroutineContext.job
        val held = job.children.toList()
        if (held.isEmpty()) return action()
        val _ = scope.launch {
            held.joinAll()
            action()
        }
    }

    override fun toString(): String = "ShutdownHold"
}
