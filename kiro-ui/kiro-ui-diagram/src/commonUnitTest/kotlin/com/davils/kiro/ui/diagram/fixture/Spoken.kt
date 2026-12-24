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

package com.davils.kiro.ui.diagram.fixture

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.diagram.speech.internal.DiagramSpeech
import com.davils.kore.core.annotation.DavilsInternal

internal val SpokenTags: List<String> = listOf("en", "de", "fr", "es", "it", "nl", "pl", "tr", "ar")

internal fun formatsOf(tag: String, isDraftAllowed: Boolean = false): Formats = Formats(
    language = Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = ""),
        regions = emptyMap(),
    ),
    isDraftAllowed = isDraftAllowed,
)

internal fun themeOf(tag: String): Theme = Theme.light().copy(formats = formatsOf(tag = tag, isDraftAllowed = true))

internal fun spoken(source: String, tag: String = "en"): String = DiagramSpeech(formatsOf(tag)).of(diagramOf(source))
