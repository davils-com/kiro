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

package com.davils.kiro.ui.code.stacktrace

import androidx.compose.runtime.Immutable

/**
 * One frame of a [StackTrace]: a function and where in the code it was.
 *
 * @property function the function, usually with its class, such as `OrderService.place`.
 * @property file the file of the function, or `null` if it is not known.
 * @property line the line in the file, or `null` if it is not known.
 * @property column the column in the line, or `null` if it is not known.
 * @property isLibrary whether the frame belongs to a library rather than to the code of the application; such frames
 * are shown in subtle text and folded.
 * @since 1.0.0
 */
@Immutable
public class StackFrame(
    public val function: String,
    public val file: String? = null,
    public val line: Int? = null,
    public val column: Int? = null,
    public val isLibrary: Boolean = false,
) {
    /**
     * Returns a copy of this [StackFrame] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        function: String = this.function,
        file: String? = this.file,
        line: Int? = this.line,
        column: Int? = this.column,
        isLibrary: Boolean = this.isLibrary,
    ): StackFrame = StackFrame(
        function = function,
        file = file,
        line = line,
        column = column,
        isLibrary = isLibrary,
    )

    override fun equals(other: Any?): Boolean = other is StackFrame && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StackFrame(" +
        "function=$function, " +
        "file=${file ?: "null"}, " +
        "line=${line ?: "null"}, " +
        "column=${column ?: "null"}, " +
        "isLibrary=$isLibrary)"

    private fun values(): List<Any?> = listOf(
        function,
        file,
        line,
        column,
        isLibrary,
    )
}
