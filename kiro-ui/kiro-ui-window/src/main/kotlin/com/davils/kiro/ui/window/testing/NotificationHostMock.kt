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

package com.davils.kiro.ui.window.testing

import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationHosts
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A [NotificationHost] for tests that shows nothing and records what it was asked to show. It opens itself.
 *
 * @property permission what the host says about the permission.
 * @property answer what a person answers when they are asked for the permission.
 * @property obstacle why the host cannot be opened, or `null` when it can.
 * @property isTaking whether the host takes the notifications.
 * @since 1.0.0
 */
@DavilsInternal
public class NotificationHostMock(
    @Volatile public var permission: NotificationPermission = NotificationPermission.Granted,
    @Volatile public var answer: NotificationPermission = NotificationPermission.Granted,
    public val obstacle: NotificationObstacle? = null,
    @Volatile public var isTaking: Boolean = true,
) : NotificationHost, NotificationHosts {
    private val received: MutableList<NotificationSpec> = CopyOnWriteArrayList()

    private val taken: MutableList<String> = CopyOnWriteArrayList()

    @Volatile
    private var listener: (NotificationSignal) -> Unit = {}

    /**
     * Who opened the host last, or `null` before that.
     *
     * @since 1.0.0
     */
    @Volatile
    public var identity: NotificationIdentity? = null
        private set

    /**
     * Whether the host was closed.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isClosed: Boolean = false
        private set

    /**
     * The notifications the host took, in their order.
     *
     * @since 1.0.0
     */
    public val shown: List<NotificationSpec>
        get() = received.toList()

    /**
     * The ids of the notifications that were taken back, in their order.
     *
     * @since 1.0.0
     */
    public val withdrawn: List<String>
        get() = taken.toList()

    override val capabilities: NotificationCapabilities
        get() = NotificationCapabilities(hasButtons = true, isReplacing = true, isResponsive = true)

    override suspend fun open(
        identity: NotificationIdentity,
        scope: CoroutineScope,
        onSignal: (NotificationSignal) -> Unit,
    ): Outcome<NotificationHost, NotificationObstacle> {
        this.identity = identity
        listener = onSignal
        val found = obstacle ?: return Outcome.Success(this)
        return Outcome.Failure(found)
    }

    override suspend fun permission(): NotificationPermission = permission

    override suspend fun requestPermission(): NotificationPermission {
        if (permission == NotificationPermission.Undecided) permission = answer
        return permission
    }

    override suspend fun show(spec: NotificationSpec): Boolean {
        if (isTaking) received += spec
        return isTaking
    }

    override suspend fun withdraw(id: String) {
        taken += id
    }

    override suspend fun close() {
        isClosed = true
    }

    /**
     * Acts as a person who did something with a notification.
     *
     * @param signal what the person did.
     * @since 1.0.0
     */
    public fun emit(signal: NotificationSignal) {
        listener(signal)
    }
}
