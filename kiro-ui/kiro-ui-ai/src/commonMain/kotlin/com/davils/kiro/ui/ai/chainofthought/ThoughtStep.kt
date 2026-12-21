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

package com.davils.kiro.ui.ai.chainofthought

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * One step of a [ChainOfThought].
 *
 * @property label what the assistant did or does in the step.
 * @property description more about the step, or an empty text.
 * @property state whether the step is done, going on or not started.
 * @property results short results of the step, such as the hosts of pages a search found, each shown as a badge.
 * @property icon the icon of the step, or `null` for the icon of its state.
 * @since 1.0.0
 */
@Immutable
public class ThoughtStep(
    public val label: String,
    public val description: String = "",
    public val state: StepState = StepState.Done,
    public val results: List<String> = emptyList(),
    public val icon: IconGraphic? = null,
) {
    /**
     * Returns a copy of this [ThoughtStep] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        label: String = this.label,
        description: String = this.description,
        state: StepState = this.state,
        results: List<String> = this.results,
        icon: IconGraphic? = this.icon,
    ): ThoughtStep = ThoughtStep(
        label = label,
        description = description,
        state = state,
        results = results,
        icon = icon,
    )

    override fun equals(other: Any?): Boolean = other is ThoughtStep && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ThoughtStep(" +
        "label=$label, " +
        "description=$description, " +
        "state=$state, " +
        "results=$results, " +
        "icon=${icon ?: "none"})"

    private fun values(): List<Any?> = listOf(
        label,
        description,
        state,
        results,
        icon,
    )
}
