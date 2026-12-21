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
 * What an [Agent] shows of an assistant: its name, its model, its instructions, its tools and the schema of its answer.
 *
 * @property name the name of the assistant.
 * @property model the name of the model the assistant runs on, or an empty text.
 * @property instructions the instructions the assistant was given, or an empty text.
 * @property tools the tools the assistant may call, in their order.
 * @property outputSchema the schema of the answer the assistant has to give, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class AgentProfile(
    public val name: String,
    public val model: String = "",
    public val instructions: String = "",
    public val tools: List<AgentTool> = emptyList(),
    public val outputSchema: String = "",
) {
    /**
     * Returns a copy of this [AgentProfile] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        model: String = this.model,
        instructions: String = this.instructions,
        tools: List<AgentTool> = this.tools,
        outputSchema: String = this.outputSchema,
    ): AgentProfile = AgentProfile(
        name = name,
        model = model,
        instructions = instructions,
        tools = tools,
        outputSchema = outputSchema,
    )

    override fun equals(other: Any?): Boolean = other is AgentProfile && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AgentProfile(" +
        "name=$name, " +
        "model=$model, " +
        "instructions=$instructions, " +
        "tools=$tools, " +
        "outputSchema=$outputSchema)"

    private fun values(): List<Any?> = listOf(
        name,
        model,
        instructions,
        tools,
        outputSchema,
    )
}
