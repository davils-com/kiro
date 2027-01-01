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

package com.davils.kiro.platform.terminal.input

private val NEWLINES: Regex = Regex("\r\n?")

/**
 * A text somebody wants to paste, with what is worth a question before.
 *
 * @property text the text as it was copied.
 * @constructor Looks at the text.
 * @since 1.0.0
 */
public class TerminalPaste(public val text: String) {
    private val unified: String = NEWLINES.replace(input = text, replacement = "\n")

    /**
     * The text as it is pasted: with one kind of line end and without control characters.
     *
     * @since 1.0.0
     */
    public val cleaned: String = unified.filter { char -> char == '\n' || char == '\t' || !char.isISOControl() }

    /**
     * Whether something was left out that could not be seen.
     *
     * @since 1.0.0
     */
    public val isChanged: Boolean get() = cleaned.length != unified.length

    /**
     * How many lines it has. More than one may run more than one command.
     *
     * @since 1.0.0
     */
    public val lines: Int get() = cleaned.count { char -> char == '\n' } + 1

    /**
     * Shows the size, never the text.
     *
     * @return the text as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalPaste(lines=$lines, isChanged=$isChanged)"
}
