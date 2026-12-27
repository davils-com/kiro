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

package com.davils.kiro.application.addon.navigation.ui.internal

import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationHandler
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kiro.application.core.activation.Limits
import kotlinx.coroutines.channels.Channel

internal class DesktopActivations : ActivationHandler {
    private val pending: Channel<Activation> = Channel(capacity = Limits.MAX_PENDING)

    override suspend fun handle(activation: Activation) {
        val isTaken = pending.trySend(activation).isSuccess
        check(isTaken) { "The navigation dropped an activation, because ${Limits.MAX_PENDING} wait already" }
    }

    suspend fun follow(target: ActivationTarget) {
        for (activation in pending) {
            taken(activation = activation, target = target)
        }
    }

    private suspend fun taken(activation: Activation, target: ActivationTarget) {
        activation.links.filter(target::allows).forEach { link -> target.link(link) }
        if (activation.files.isNotEmpty()) target.files(activation.files)
        val isShown = activation.source == ActivationSource.Forwarded && target.isShownOnHandoff
        if (isShown) target.show()
    }

    override fun toString(): String = "DesktopActivations"
}
