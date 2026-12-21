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

package com.davils.kiro.ui.ai.plan

import androidx.compose.runtime.Immutable

/**
 * What a [Plan] shows: its title, its description and its steps.
 *
 * @property title the title of the plan.
 * @property steps the steps of the plan, in their order.
 * @property description a short description of the plan, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class PlanOutline(
    public val title: String,
    public val steps: List<String>,
    public val description: String = "",
) {
    /**
     * Returns a copy of this [PlanOutline] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        title: String = this.title,
        steps: List<String> = this.steps,
        description: String = this.description,
    ): PlanOutline = PlanOutline(
        title = title,
        steps = steps,
        description = description,
    )

    override fun equals(other: Any?): Boolean = other is PlanOutline && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PlanOutline(" +
        "title=$title, " +
        "steps=$steps, " +
        "description=$description)"

    private fun values(): List<Any?> = listOf(
        title,
        steps,
        description,
    )
}
