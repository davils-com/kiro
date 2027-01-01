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

package com.davils.kiro.platform.terminal.process

import com.davils.kiro.platform.terminal.TerminalSize

/**
 * A program that runs in a terminal of the operating system.
 *
 * @since 1.0.0
 */
public interface TerminalProcess {
    /**
     * The number the system gave it.
     *
     * @since 1.0.0
     */
    public val id: Long

    /**
     * The name of the program in front, such as an editor the shell started, or `null` while the shell waits for a
     * command.
     *
     * @since 1.0.0
     */
    public val running: String?

    /**
     * Hands bytes to the program without waiting for it.
     *
     * @param bytes the bytes.
     * @return whether they were taken. They are not when the program ended or left too much unread.
     * @since 1.0.0
     */
    public fun write(bytes: ByteArray): Boolean

    /**
     * Gives the terminal another size, which the program learns.
     *
     * @param size the size.
     * @since 1.0.0
     */
    public fun resize(size: TerminalSize)

    /**
     * Waits until the program ended and everything it wrote was taken.
     *
     * @return the code it ended with. A signal counts as 128 and its number.
     * @since 1.0.0
     */
    public suspend fun end(): Int

    /**
     * Ends the program and everything it started, first kindly and after a moment by force, and waits for the end.
     *
     * @since 1.0.0
     */
    public suspend fun stop()
}
