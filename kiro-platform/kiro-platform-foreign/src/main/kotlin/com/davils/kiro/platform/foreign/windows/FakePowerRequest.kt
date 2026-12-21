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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.ConcurrentHashMap

/**
 * A [PowerRequest] for tests that keeps the kinds that are set.
 *
 * @property reason the reason it was created with.
 * @constructor Creates the request.
 * @since 1.0.0
 */
@DavilsInternal
public class FakePowerRequest(public val reason: String) : PowerRequest {
    private val set: MutableSet<PowerRequestKind> = ConcurrentHashMap.newKeySet()

    /**
     * Whether it was closed.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isClosed: Boolean = false
        private set

    /**
     * The kinds that are set now.
     *
     * @since 1.0.0
     */
    public val kinds: Set<PowerRequestKind> get() = set.toSet()

    override fun set(kind: PowerRequestKind): Boolean {
        if (isClosed) return false
        set += kind
        return true
    }

    override fun clear(kind: PowerRequestKind): Boolean = !isClosed && set.remove(kind)

    override fun close() {
        set.clear()
        isClosed = true
    }

    /**
     * Shows the number of kinds and whether it is closed.
     *
     * @return the request as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakePowerRequest(kinds=${set.size}, isClosed=$isClosed)"
}
