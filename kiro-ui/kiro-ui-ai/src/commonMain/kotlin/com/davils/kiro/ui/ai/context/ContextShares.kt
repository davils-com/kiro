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

internal class ContextShares(usage: ContextUsage, warningAt: Float, criticalAt: Float) {
    val fraction: Float = fractionOf(usage)

    val tone: ContextTone = ContextTone.Critical.takeIf { fraction >= criticalAt }
        ?: ContextTone.Warning.takeIf { fraction >= warningAt }
        ?: ContextTone.Normal

    val parts: List<Pair<ContextPart, Long>> = listOfNotNull(
        usage.inputTokens?.let { count -> ContextPart.Input to count },
        usage.outputTokens?.let { count -> ContextPart.Output to count },
        usage.reasoningTokens?.let { count -> ContextPart.Reasoning to count },
        usage.cachedTokens?.let { count -> ContextPart.Cache to count },
    )

    private fun fractionOf(usage: ContextUsage): Float {
        if (usage.maxTokens <= 0L) return 0f
        val share = usage.usedTokens.toDouble() / usage.maxTokens.toDouble()
        return share.toFloat().coerceIn(minimumValue = 0f, maximumValue = 1f)
    }
}
