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

package com.davils.kiro.ui.ai.fixture

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.ui.ai.context.ContextStyles
import com.davils.kiro.ui.ai.context.ContextText
import com.davils.kiro.ui.ai.context.ContextUsage
import com.davils.kiro.ui.ai.micselector.MicSelectorStyles
import com.davils.kiro.ui.ai.micselector.MicSelectorText
import com.davils.kiro.ui.ai.transcription.TranscriptionStyles
import com.davils.kiro.ui.ai.transcription.TranscriptionText
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

class TextHolderTest : FunSpec({
    val light = Theme.light()
    val german = meterTheme(tag = "de")

    test("styles that write texts equal each other in the same language and differ across languages") {
        ContextStyles.Default.resolve(light) shouldBe ContextStyles.Default.resolve(light)
        ContextStyles.Default.resolve(light).hashCode() shouldBe ContextStyles.Default.resolve(light).hashCode()
        ContextStyles.Default.resolve(light) shouldNotBe ContextStyles.Default.resolve(german)
        TranscriptionStyles.Default.resolve(light) shouldBe TranscriptionStyles.Default.resolve(light)
        TranscriptionStyles.Default.resolve(light) shouldNotBe TranscriptionStyles.Default.resolve(german)
        MicSelectorStyles.Default.resolve(light) shouldBe MicSelectorStyles.Default.resolve(light)
        MicSelectorStyles.Default.resolve(light) shouldNotBe MicSelectorStyles.Default.resolve(german)
    }

    test("text holders equal only holders of the same formats") {
        ContextText(light.formats) shouldBe ContextText(light.formats)
        ContextText(light.formats).hashCode() shouldBe light.formats.hashCode()
        ContextText(light.formats) shouldNotBe Any()
        TranscriptionText(light.formats) shouldBe TranscriptionText(light.formats)
        TranscriptionText(light.formats).hashCode() shouldBe light.formats.hashCode()
        TranscriptionText(light.formats) shouldNotBe Any()
        MicSelectorText(light.formats) shouldBe MicSelectorText(light.formats)
        MicSelectorText(light.formats).hashCode() shouldBe light.formats.hashCode()
        MicSelectorText(light.formats) shouldNotBe Any()
    }

    test("a full usage describes every count and its cost") {
        val usage = ContextUsage(
            usedTokens = 1L,
            maxTokens = 2L,
            inputTokens = 1L,
            outputTokens = 1L,
            reasoningTokens = 1L,
            cachedTokens = 1L,
            cost = Money(amount = Decimal.of(text = "1"), currency = "USD"),
        )

        usage.toString() shouldContain "cachedTokens=1"
        usage.toString() shouldContain "cost="
    }
})
