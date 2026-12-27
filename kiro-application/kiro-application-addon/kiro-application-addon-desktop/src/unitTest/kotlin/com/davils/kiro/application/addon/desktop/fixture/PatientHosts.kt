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
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.atomic.AtomicInteger

internal class PatientHosts(private val mock: NotificationHostMock) : NotificationHosts {
    private val asked: AtomicInteger = AtomicInteger()

    val answer: CompletableDeferred<NotificationPermission> = CompletableDeferred()

    val questions: Int get() = asked.get()

    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        val _ = mock.open(identity = identity, scope = scope, onSignal = onSignal)
        return Outcome.Success(Patient())
    }

    private inner class Patient : NotificationHost by mock {
        override suspend fun requestPermission(): NotificationPermission {
            asked.incrementAndGet()
            return answer.await().also { decided -> mock.permission = decided }
        }
    }
}
