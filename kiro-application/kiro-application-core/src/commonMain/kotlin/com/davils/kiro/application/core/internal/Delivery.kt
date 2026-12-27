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

import com.davils.konfetti.core.EventBus
import com.davils.konfetti.core.observe.TopicSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class Delivery(private val events: EventBus) {
    suspend fun settle(limit: Duration) {
        val _ = withTimeoutOrNull(limit) { while (isPending()) delay(INTERVAL) }
    }

    private fun isPending(): Boolean = events.snapshot().topics.any(::isPending)

    private fun isPending(topic: TopicSnapshot): Boolean {
        val isQueued = topic.consumers.isNotEmpty() && topic.metrics.queued > 0
        return isQueued || topic.consumers.values.any { consumer -> consumer.received > consumer.settled }
    }

    private companion object {
        val INTERVAL: Duration = 10.milliseconds
    }
}
