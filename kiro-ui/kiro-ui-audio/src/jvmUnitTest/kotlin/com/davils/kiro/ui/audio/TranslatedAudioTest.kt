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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.audio

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private val TAGS: List<String> = listOf("en", "de", "fr", "es", "it", "nl", "pl", "tr", "ar")

private fun formatsOf(tag: String, isDraftAllowed: Boolean = false): Formats = Formats(
    language = Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = ""),
        regions = emptyMap(),
    ),
    isDraftAllowed = isDraftAllowed,
)

private fun labelsOf(theme: Theme): List<String> {
    val labels = defaultAudioControlsStyle(theme).labels
    return listOf(labels.play, labels.pause, labels.previous, labels.next, labels.shuffle, labels.repeat) +
        listOf(labels.mute, labels.queue, labels.seek, labels.nothingPlaying)
}

private fun textsOf(formats: Formats): List<String> {
    val theme = Theme.light().copy(formats = formats)
    return labelsOf(theme)
}

class TranslatedAudioTest : FunSpec({
    test("the components speak the language of their theme") {
        val german = textsOf(formatsOf("de"))
        listOf("Wiedergabe", "Warteschlange").forEach { text ->
            german shouldContain text
        }
        textsOf(Theme.light().formats) shouldContain "Play"
    }

    test("a draft shows only where it is allowed, and every language has every text") {
        textsOf(formatsOf("fr")) shouldContainExactly textsOf(formatsOf("en"))
        val spoken = TAGS.map { tag -> textsOf(formatsOf(tag = tag, isDraftAllowed = true)) }
        spoken.distinct().size shouldBe TAGS.size
        spoken.flatten().all(String::isNotBlank) shouldBe true
    }
})
