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

package com.davils.kiro.ui.ai.context

import androidx.compose.runtime.Immutable
import com.davils.kiro.translation.core.number.Money

private const val NONE: String = "none"

/**
 * How much of its context window an assistant used, as the caller counted it: the tokens in use and the most it takes,
 * the parts they come from where known, and what they cost.
 *
 * @property usedTokens the tokens in use.
 * @property maxTokens the most tokens the context window takes.
 * @property inputTokens the tokens of the input, or `null` when unknown.
 * @property outputTokens the tokens of the output, or `null` when unknown.
 * @property reasoningTokens the tokens the assistant spent on reasoning, or `null` when unknown.
 * @property cachedTokens the tokens read from a cache, or `null` when unknown.
 * @property cost what the tokens cost, or `null` when unknown.
 * @since 1.0.0
 */
@Immutable
public class ContextUsage(
    public val usedTokens: Long,
    public val maxTokens: Long,
    public val inputTokens: Long? = null,
    public val outputTokens: Long? = null,
    public val reasoningTokens: Long? = null,
    public val cachedTokens: Long? = null,
    public val cost: Money? = null,
) {
    /**
     * Returns a copy of this [ContextUsage] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        usedTokens: Long = this.usedTokens,
        maxTokens: Long = this.maxTokens,
        inputTokens: Long? = this.inputTokens,
        outputTokens: Long? = this.outputTokens,
        reasoningTokens: Long? = this.reasoningTokens,
        cachedTokens: Long? = this.cachedTokens,
        cost: Money? = this.cost,
    ): ContextUsage = ContextUsage(
        usedTokens = usedTokens,
        maxTokens = maxTokens,
        inputTokens = inputTokens,
        outputTokens = outputTokens,
        reasoningTokens = reasoningTokens,
        cachedTokens = cachedTokens,
        cost = cost,
    )

    override fun equals(other: Any?): Boolean = other is ContextUsage && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ContextUsage(" +
        "usedTokens=$usedTokens, " +
        "maxTokens=$maxTokens, " +
        "inputTokens=${inputTokens ?: NONE}, " +
        "outputTokens=${outputTokens ?: NONE}, " +
        "reasoningTokens=${reasoningTokens ?: NONE}, " +
        "cachedTokens=${cachedTokens ?: NONE}, " +
        "cost=${cost ?: NONE})"

    private fun values(): List<Any?> = listOf(
        usedTokens,
        maxTokens,
        inputTokens,
        outputTokens,
        reasoningTokens,
        cachedTokens,
        cost,
    )
}
