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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kaddon.core.addon.AddonContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val BYTE_MASK: Int = 0xFF

private val POLL: Duration = 50.milliseconds

private val PAUSE: Duration = 100.milliseconds

private val CONNECT_TIMEOUT: Duration = 2.seconds

private val ATTEMPT_TIMEOUT: Duration = 5.seconds

private val ENDING_TIMEOUT: Duration = 25.seconds

internal class Approach(
    private val context: AddonContext,
    private val platform: InstancePlatform,
    private val installation: Installation,
    private val election: Election,
    private val hello: Hello,
    private val forward: Forward,
) {
    private val identity: Identity = Identity(installation)
    private var last: Handed = Handed.Lost

    var seat: Seat.Held? = null
        private set

    suspend fun perform(timeout: Duration, onWaiting: () -> Unit): Handed {
        var isPerformed = false
        try {
            val handed = performed(timeout, onWaiting)
            isPerformed = true
            return handed
        } finally {
            if (!isPerformed) withContext(NonCancellable) { seat?.run { release() } }
        }
    }

    private suspend fun performed(timeout: Duration, onWaiting: () -> Unit): Handed {
        val _ = withTimeoutOrNull(timeout) { reached() }
        val isWaiting = seat == null && last == Handed.Lost && Ending(installation).isAnnounced()
        if (isWaiting) {
            onWaiting()
            val _ = withTimeoutOrNull(ENDING_TIMEOUT - timeout) { reached() }
        }
        return last
    }

    private tailrec suspend fun reached() {
        last = attempted()
        if (last.isFinal || isElected()) return
        delay(pauseAfter(last))
        reached()
    }

    private suspend fun attempted(): Handed {
        val name = identity.read()?.let { id -> Identity.nameOf(host = context.host.name, id = id) }
        val link = name?.let { found -> platform.courier.connect(found, CONNECT_TIMEOUT) } ?: return Handed.Lost
        val handover = Handover(link, platform.foreground)
        return withTimeoutOrNull(ATTEMPT_TIMEOUT) { handover.perform(hello, forward) } ?: Handed.Lost
    }

    private suspend fun isElected(): Boolean {
        withContext(NonCancellable) { seat = election.elect() as? Seat.Held }
        return seat != null
    }

    private fun pauseAfter(handed: Handed): Duration {
        if (handed == Handed.Lost) return POLL
        val random = context.entropy.nextBytes(1)
        val jitter = random[0].toInt() and BYTE_MASK
        return PAUSE + jitter.milliseconds
    }
}
