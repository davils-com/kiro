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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.desktop.fixture

import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

internal class HeldHosts(private val mock: NotificationHostMock) : NotificationHosts {
    val holding: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val overlapping: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        val _ = mock.open(identity = identity, scope = scope, onSignal = onSignal)
        return Outcome.Success(Held())
    }

    private inner class Held : NotificationHost by mock {
        override suspend fun show(spec: NotificationSpec): Boolean {
            showing.value = true
            try {
                val _ = holding.first { isHeld -> !isHeld }
                return mock.show(spec)
            } finally {
                showing.value = false
            }
        }

        override suspend fun close() {
            overlapping.value = showing.value
            mock.close()
        }
    }
}
