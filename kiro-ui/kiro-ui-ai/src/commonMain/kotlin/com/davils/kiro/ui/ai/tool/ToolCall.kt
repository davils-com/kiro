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

package com.davils.kiro.ui.ai.tool

import androidx.compose.runtime.Immutable

/**
 * What a [Tool] shows of a call: its input, its output and its error, each as code.
 *
 * @property input the input of the call, such as its arguments in JSON, or an empty text.
 * @property output the output of the call, or an empty text while there is none.
 * @property error the error of a call that failed, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class ToolCall(
    public val input: String = "",
    public val output: String = "",
    public val error: String = "",
) {
    /**
     * Returns a copy of this [ToolCall] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(input: String = this.input, output: String = this.output, error: String = this.error): ToolCall =
        ToolCall(
            input = input,
            output = output,
            error = error,
        )

    override fun equals(other: Any?): Boolean = other is ToolCall && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ToolCall(" +
        "input=$input, " +
        "output=$output, " +
        "error=$error)"

    private fun values(): List<Any?> = listOf(
        input,
        output,
        error,
    )
}
