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

package com.davils.kiro.platform.terminal.process.shell

/**
 * A shell of the computer.
 *
 * @property program the absolute path of its program.
 * @property label the name to show when the one of its [kind] does not fit, or `null`.
 * @constructor Describes a shell.
 * @since 1.0.0
 */
public class Shell(public val program: String, public val label: String? = null) {
    /**
     * What language it speaks.
     *
     * @since 1.0.0
     */
    public val kind: ShellKind get() = ShellKind.of(program)

    /**
     * The name to show.
     *
     * @since 1.0.0
     */
    public val name: String get() = label ?: kind.label.ifEmpty { ShellKind.nameOf(program) }

    /**
     * Compares the program and the label.
     *
     * @param other what to compare with.
     * @return whether both are the same shell.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is Shell && program == other.program && label == other.label

    /**
     * Returns the hash of the program and the label.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(program, label).hashCode()

    /**
     * Shows the kind, never the path.
     *
     * @return the shell as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Shell($kind)"
}
