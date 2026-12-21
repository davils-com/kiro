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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.atomic.AtomicBoolean

/**
 * A file descriptor of Unix that was received or is to be sent, such as the inhibitor lock of logind. Whoever holds
 * it closes it once; a second close does nothing.
 *
 * @property number the number of the descriptor in this process.
 * @param closer closes the number.
 * @constructor Takes the ownership of the descriptor.
 * @since 1.0.0
 */
@DavilsInternal
public class UnixFd(public val number: Int, private val closer: (Int) -> Unit) : AutoCloseable {
    private val closed: AtomicBoolean = AtomicBoolean(false)

    /**
     * Whether the descriptor is still open.
     *
     * @since 1.0.0
     */
    public val isOpen: Boolean get() = !closed.get()

    /**
     * Closes the descriptor once.
     *
     * @since 1.0.0
     */
    override fun close() {
        if (closed.compareAndSet(false, true)) closer(number)
    }

    /**
     * Shows whether it is open, never the number.
     *
     * @return the descriptor as text.
     * @since 1.0.0
     */
    override fun toString(): String = "UnixFd(isOpen=$isOpen)"
}
