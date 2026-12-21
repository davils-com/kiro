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

package com.davils.kiro.ui.ai.agent

import androidx.compose.runtime.Immutable

/**
 * A tool an [AgentProfile] may call: its name, what it does and the schema of its input.
 *
 * @property name the name of the tool.
 * @property description what the tool does, or an empty text.
 * @property schema the schema of the input of the tool, such as JSON Schema, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class AgentTool(
    public val name: String,
    public val description: String = "",
    public val schema: String = "",
) {
    /**
     * Returns a copy of this [AgentTool] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        description: String = this.description,
        schema: String = this.schema,
    ): AgentTool = AgentTool(
        name = name,
        description = description,
        schema = schema,
    )

    override fun equals(other: Any?): Boolean = other is AgentTool && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AgentTool(" +
        "name=$name, " +
        "description=$description, " +
        "schema=$schema)"

    private fun values(): List<Any?> = listOf(
        name,
        description,
        schema,
    )
}
