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

package com.davils.kiro.platform.terminal.frame

import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A command of the shell, known only when the shell tells where its prompts are.
 *
 * @property number the number of the command in this terminal.
 * @property line the line its prompt begins on.
 * @property text what was typed, or `null` when the shell did not say.
 * @property startedAt when it started, or `null` while it is being typed.
 * @property duration how long it ran, or `null` while it runs or is being typed.
 * @property exitCode how it ended, or `null` when nobody knows yet.
 * @property input where what is typed begins, or `null` when the shell did not say or the line is gone.
 * @since 1.0.0
 */
public class TerminalCommand(
    public val number: Long,
    public val line: Long,
    public val text: String?,
    public val startedAt: Instant?,
    public val duration: Duration?,
    public val exitCode: Int?,
    public val input: TerminalPlace? = null,
) {
    /**
     * Whether it runs at the moment.
     *
     * @since 1.0.0
     */
    public val isRunning: Boolean get() = startedAt != null && duration == null

    /**
     * Shows the number and the end, never what was typed.
     *
     * @return the command as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalCommand($number, line=$line, exitCode=${exitCode ?: ""})"
}
