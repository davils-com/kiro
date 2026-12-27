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
import java.lang.foreign.MemorySegment
import java.util.concurrent.CompletableFuture
import kotlin.time.Duration

/**
 * A window that only receives messages, with a thread of its own that runs its message loop.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface MessageWindow : AutoCloseable {
    /**
     * The handle of the window, `HWND`.
     *
     * @since 1.0.0
     */
    public val handle: MemorySegment

    /**
     * Whether the window still runs.
     *
     * @since 1.0.0
     */
    public val isOpen: Boolean

    /**
     * Runs an action on the thread of the window and waits for it, as some functions of Windows require.
     *
     * @param T the type of the result.
     * @param action the action.
     * @return what the action returned.
     * @throws IllegalStateException if the window is closed or the action did not end in time.
     * @since 1.0.0
     */
    public fun <T> onThread(action: () -> T): T

    /**
     * Waits on the thread of the window within a message until something is done, and meanwhile runs the actions of
     * [onThread], so that nobody waits for a thread that waits itself.
     *
     * @param done what is waited for.
     * @param limit how long to wait at most.
     * @since 1.0.0
     */
    public fun serveUntil(done: CompletableFuture<*>, limit: Duration)

    /**
     * Ends the message loop, destroys the window and unregisters its class, waiting a bounded time for the thread.
     *
     * @since 1.0.0
     */
    override fun close()
}
