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

package com.davils.kiro.ui.core.translation

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.observed
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun formatsOf(tag: String, data: String = ""): Formats = Formats(
    Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = data),
        regions = emptyMap(),
    ),
)

private val German: Formats = formatsOf("de")

private val Arabic: Formats = formatsOf(tag = "ar", data = "dir=rtl")

private val language: Message =
    Message.translated(id = "language", arguments = emptyList()) { formats -> "${formats.language}" }

class FormatsProviderTest : FunSpec({
    test("gives its content the language, its texts and its direction") {
        val shown = observed(initial = "") { observe ->
            FormatsProvider(formats = Arabic) { observe("${language.text()} ${LocalLayoutDirection.current}") }
        }
        shown shouldBe "ar Rtl"
        val inner = observed(initial = "") { observe ->
            FormatsProvider(formats = Arabic) {
                FormatsProvider(formats = German) { observe("${language.text()} ${LocalLayoutDirection.current}") }
            }
        }
        inner shouldBe "de Ltr"
    }

    test("keeps the direction around it without a language") {
        val direction = observed(initial = LayoutDirection.Ltr) { observe ->
            FormatsProvider(formats = Arabic) {
                FormatsProvider(formats = Theme.light().formats) { observe(LocalLayoutDirection.current) }
            }
        }
        direction shouldBe LayoutDirection.Rtl
    }

    test("a theme speaks the language around it, unless it has one of its own") {
        val taken = observed<Formats?>(initial = null) { observe ->
            FormatsProvider(formats = German) {
                ThemeProvider(theme = Theme.light()) { observe(Theme.current.formats) }
            }
        }
        taken shouldBe German
        val own = observed<Formats?>(initial = null) { observe ->
            FormatsProvider(formats = German) {
                ThemeProvider(theme = Theme.light().copy(formats = Arabic)) { observe(LocalFormats.current) }
            }
        }
        own shouldBe Arabic
        val shaped = observed<LocaleList?>(initial = null) { observe ->
            FormatsProvider(formats = German) {
                ThemeProvider(theme = Theme.light()) { observe(LocalTextStyle.current.localeList) }
            }
        }
        shaped shouldBe LocaleList("de")
    }
})
