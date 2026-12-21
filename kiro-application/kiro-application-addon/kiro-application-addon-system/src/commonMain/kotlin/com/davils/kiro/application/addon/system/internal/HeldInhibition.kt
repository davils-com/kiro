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

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.InhibitionEnding
import com.davils.kiro.application.addon.system.InhibitionHandle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration
import kotlin.time.TimeMark

@OptIn(ExperimentalAtomicApi::class)
internal class HeldInhibition(
    val holder: AddonId,
    override val kind: Inhibition,
    override val reason: InhibitReason,
    val timeout: Duration,
    private val granted: TimeMark,
    private val held: AutoCloseable,
    private val onEnd: (HeldInhibition, InhibitionEnding) -> Unit,
) : InhibitionHandle {
    private val ended: AtomicBoolean = AtomicBoolean(false)

    @Volatile
    private var expiry: Job? = null

    override val isHeld: Boolean get() = !ended.load()

    val heldFor: Duration get() = granted.elapsedNow()

    fun expireAfter(scope: CoroutineScope, after: Duration) {
        val previous = expiry
        expiry = scope.launch {
            delay(after)
            end(InhibitionEnding.Expired)
        }
        previous?.cancel()
    }

    fun shortenTo(scope: CoroutineScope, limit: Duration) {
        if (!isHeld || timeout <= limit) return
        expireAfter(scope, (limit - heldFor).coerceAtLeast(Duration.ZERO))
    }

    fun end(ending: InhibitionEnding): Boolean {
        if (!ended.compareAndSet(expectedValue = false, newValue = true)) return false
        expiry?.cancel()
        val _ = runCatching { held.close() }
        onEnd(this, ending)
        return true
    }

    override fun close() {
        val _ = end(InhibitionEnding.Released)
    }

    override fun toString(): String = "InhibitionHandle($kind, $reason, isHeld=$isHeld)"
}
