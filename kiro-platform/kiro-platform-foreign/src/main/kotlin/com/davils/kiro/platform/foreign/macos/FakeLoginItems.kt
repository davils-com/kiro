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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.atomic.AtomicInteger

/**
 * [LoginItems] for tests, which keeps the status in memory and never touches the login items of the computer.
 *
 * @property bundlePath the path of the bundle [bundle] answers, or `null` for a development run.
 * @property current the status [status] answers, or `null` as below macOS 13.
 * @constructor Creates the login items.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeLoginItems(
    @Volatile public var bundlePath: String? = "/Applications/Plant.app",
    @Volatile public var current: LoginItemStatus? = LoginItemStatus.NotRegistered,
) : LoginItems {
    private val registrations: AtomicInteger = AtomicInteger(0)
    private val unregistrations: AtomicInteger = AtomicInteger(0)

    /**
     * Whether a registration waits for the approval of the user, as when the user turned the item off in the
     * settings of the system.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isApprovalRequired: Boolean = false

    /**
     * Whether every registration and removal fails, as when macOS refuses it.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isRefusing: Boolean = false

    /**
     * How many times the application was registered.
     *
     * @since 1.0.0
     */
    public val registered: Int get() = registrations.get()

    /**
     * How many times the application was removed.
     *
     * @since 1.0.0
     */
    public val unregistered: Int get() = unregistrations.get()

    override fun bundle(): String? = bundlePath

    override fun status(): LoginItemStatus? = current

    override fun register(): Boolean {
        if (isRefusing || current == null) return false
        val _ = registrations.incrementAndGet()
        current = LoginItemStatus.RequiresApproval.takeIf { isApprovalRequired } ?: LoginItemStatus.Enabled
        return true
    }

    override fun unregister(): Boolean {
        if (isRefusing || current == null) return false
        val _ = unregistrations.incrementAndGet()
        current = LoginItemStatus.NotRegistered
        return true
    }

    /**
     * Shows the status and the counts, never the path.
     *
     * @return the login items as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "FakeLoginItems(status=${current ?: "unavailable"}, registered=$registered, unregistered=$unregistered)"
}
