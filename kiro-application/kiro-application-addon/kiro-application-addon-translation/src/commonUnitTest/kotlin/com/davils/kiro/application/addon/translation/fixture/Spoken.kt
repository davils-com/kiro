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

package com.davils.kiro.application.addon.translation.fixture

import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LanguageMatching
import com.davils.kiro.translation.core.locale.Languages
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.message.TextCatalog
import com.davils.kiro.translation.core.message.TextCatalogs
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

private fun languageOf(tag: String, isDraft: Boolean = false): Language = Language(
    tag = LanguageTag.of(tag),
    fallback = null,
    isDraft = isDraft,
    data = LocaleData(parent = null, text = ""),
    regions = emptyMap(),
)

private val greetings: TextCatalogs<String> = TextCatalogs(
    source = TextCatalog(tag = "en", isDraft = false) { "Hello" },
    translations = listOf(
        TextCatalog(tag = "de", isDraft = false) { "Hallo" },
        TextCatalog(tag = "fr", isDraft = true) { "Bonjour" },
    ),
)

internal val ShopLanguages: Languages = listOf(languageOf("en"), languageOf("de"), languageOf("fr", isDraft = true))
    .let { languages ->
        val matching = LanguageMatching(likely = "", aliases = "", matches = "gsw=de", parents = "")
        Languages(source = languages.first(), all = languages, matching = matching)
    }

internal val Greeting: Message =
    Message.translated(id = "shop.greeting", arguments = emptyList()) { formats -> greetings.of(formats) }
