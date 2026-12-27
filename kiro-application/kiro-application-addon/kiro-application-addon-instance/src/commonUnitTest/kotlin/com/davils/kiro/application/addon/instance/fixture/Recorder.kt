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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kiro.application.addon.instance.InstanceEvent
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration

internal class Recorder(private val pace: Duration = Duration.ZERO) : ActivationHandler {
    private val handled: MutableStateFlow<List<Activation>> = MutableStateFlow(emptyList())
    private val published: MutableStateFlow<List<InstanceEvent>> = MutableStateFlow(emptyList())

    val activations: List<Activation> get() = handled.value

    val events: List<InstanceEvent> get() = published.value

    override suspend fun handle(activation: Activation) {
        delay(pace)
        handled.update { current -> current + activation }
    }

    fun publish(event: InstanceEvent) {
        published.update { current -> current + event }
    }

    suspend fun awaitActivations(count: Int): List<Activation> =
        withTimeout(WAIT) { handled.first { current -> current.size >= count } }

    suspend fun awaitEvent(event: InstanceEvent): List<InstanceEvent> =
        withTimeout(WAIT) { published.first { current -> event in current } }
}
