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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated

/**
 * The pages of WebView2, each on a thread of its own. What is sent and received is the protocol of the web engines.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object ChromiumLibrary {
    /**
     * Whether pages can be opened, which needs the runtime of WebView2.
     *
     * @since 1.0.0
     */
    public val isPresent: Boolean get() = NativeLibrary.isPresent && isolated(::version).getOrNull() != null

    /**
     * Asks for the version of the runtime.
     *
     * @return the version, or `null` when there is no runtime.
     * @since 1.0.0
     */
    public external fun version(): String?

    /**
     * Opens a page.
     *
     * @return the number of the page, or `0` when it did not open.
     * @since 1.0.0
     */
    public external fun open(): Long

    /**
     * Sends a command to a page.
     *
     * @param page the number of the page.
     * @param message the command.
     * @return whether the page took it.
     * @since 1.0.0
     */
    public external fun send(page: Long, message: ByteArray): Boolean

    /**
     * Waits for the next event of a page.
     *
     * @param page the number of the page.
     * @return the event, or `null` once the page is closed.
     * @since 1.0.0
     */
    public external fun receive(page: Long): ByteArray?

    /**
     * Closes a page.
     *
     * @param page the number of the page.
     * @since 1.0.0
     */
    public external fun close(page: Long)
}
