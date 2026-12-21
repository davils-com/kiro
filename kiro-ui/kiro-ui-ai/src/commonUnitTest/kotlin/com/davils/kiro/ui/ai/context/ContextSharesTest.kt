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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MAX: Long = 1_000L
private const val WARNING: Float = 0.75f
private const val CRITICAL: Float = 0.9f

class ContextSharesTest : FunSpec({
    fun sharesOf(usage: ContextUsage): ContextShares =
        ContextShares(usage = usage, warningAt = WARNING, criticalAt = CRITICAL)

    test("give the share of the window in use") {
        sharesOf(ContextUsage(usedTokens = 250L, maxTokens = MAX)).fraction.shouldBe(expected = 0.25f)
    }

    test("keep the share between nothing and all") {
        sharesOf(ContextUsage(usedTokens = 3_000L, maxTokens = MAX)).fraction shouldBe 1f
        sharesOf(ContextUsage(usedTokens = -5L, maxTokens = MAX)).fraction shouldBe 0f
    }

    test("treat a window without room as unused") {
        sharesOf(ContextUsage(usedTokens = 10L, maxTokens = 0L)).fraction shouldBe 0f
    }

    test("warn from the warning share on and turn critical from the critical share on") {
        sharesOf(ContextUsage(usedTokens = 749L, maxTokens = MAX)).tone shouldBe ContextTone.Normal
        sharesOf(ContextUsage(usedTokens = 750L, maxTokens = MAX)).tone shouldBe ContextTone.Warning
        sharesOf(ContextUsage(usedTokens = 900L, maxTokens = MAX)).tone shouldBe ContextTone.Critical
    }

    test("list only the parts that are known, in their order") {
        val usage = ContextUsage(usedTokens = 600L, maxTokens = MAX, outputTokens = 200L, cachedTokens = 50L)

        sharesOf(usage).parts.joinToString(separator = " ") { (part, count) -> "$part=$count" } shouldBe
            "Output=200 Cache=50"
    }

    test("list every part when all are known") {
        val usage = ContextUsage(
            usedTokens = 600L,
            maxTokens = MAX,
            inputTokens = 300L,
            outputTokens = 200L,
            reasoningTokens = 100L,
            cachedTokens = 50L,
        )

        sharesOf(usage).parts.map { (part, _) -> part } shouldBe ContextPart.entries
    }
})
