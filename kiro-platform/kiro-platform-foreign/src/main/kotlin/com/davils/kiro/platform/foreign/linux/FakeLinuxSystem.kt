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

package com.davils.kiro.platform.foreign.linux

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.util.concurrent.ConcurrentHashMap

/**
 * A [LinuxSystem] for tests that lets a test jump the clock.
 *
 * @constructor Creates the system; it allows everything until [isRefusing] is set.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeLinuxSystem : LinuxSystem {
    private val clockListeners: MutableSet<() -> Unit> = ConcurrentHashMap.newKeySet()

    /**
     * Whether every function fails, as when Linux refuses or native access is not allowed.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isRefusing: Boolean = false

    /**
     * How many listeners follow the clock now.
     *
     * @since 1.0.0
     */
    public val clockFollowers: Int get() = clockListeners.size

    /**
     * Tells every listener of the clock that it jumped, contained.
     *
     * @since 1.0.0
     */
    public fun jump() {
        clockListeners.forEach { listener -> val _ = isolated { listener() } }
    }

    override fun followClock(listener: () -> Unit): AutoCloseable? {
        if (isRefusing) return null
        clockListeners += listener
        return AutoCloseable { clockListeners -= listener }
    }

    /**
     * Shows the number of listeners.
     *
     * @return the system as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakeLinuxSystem(clockFollowers=$clockFollowers)"
}
