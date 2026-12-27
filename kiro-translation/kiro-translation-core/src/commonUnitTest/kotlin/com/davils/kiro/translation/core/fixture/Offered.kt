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

package com.davils.kiro.translation.core.fixture

import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LanguageMatching
import com.davils.kiro.translation.core.locale.Languages
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

private const val ROOT: String = """
n.sys=latn
digits.latn=0123456789
s.latn.decimal=.
s.latn.group=,
s.latn.minus=-
s.latn.plus=+
s.latn.percent=%
p.latn.dec=#,##0.###
p.latn.pct=#,##0%
"""

private const val GERMAN: String = """
s.latn.decimal=,
s.latn.group=.
pl.c.one=i = 1 and v = 0
name.en=Englisch
name.de=Deutsch
"""

private const val ARABIC: String = """
dir=rtl
n.sys=arab
digits.arab=٠١٢٣٤٥٦٧٨٩
s.arab.decimal=٫
s.arab.group=٬
"""

private const val CLOCK: String = """
t.fmt.short=HH:mm
d.av.h=h a
d.av.hm=h:mm B
d.av.hms=h:mm:ss a
d.per.am=AM
d.per.pm=PM
d.per.rules=evening1:1080:1260 night1:1260:360
d.per.evening1=in the evening
"""

private val WEEK: String = listOf(
    "w" to "Sunday Monday Tuesday Wednesday Thursday Friday Saturday",
    "a" to "Sun Mon Tue Wed Thu Fri Sat",
    "s" to "Su Mo Tu We Th Fr Sa",
    "n" to "S M T W T F S",
).joinToString("\n") { (form, names) -> "d.day.s.$form=" + names.replace(oldChar = ' ', newChar = '\u001F') }

internal object Offered {
    private val root: LocaleData = LocaleData(parent = null, text = ROOT)

    val English: Language = languageOf(tag = "en", text = "pl.c.one=i = 1 and v = 0\nname.en=English")

    val German: Language = languageOf(tag = "de", text = GERMAN, fallback = English)

    val Bavarian: Language = languageOf(tag = "bar", fallback = German)

    val Arabic: Language = languageOf(tag = "ar", text = ARABIC, fallback = English)

    val Clock: Language = languageOf(tag = "en-GB", text = CLOCK + WEEK)

    fun languageOf(tag: String, text: String = "", fallback: Language? = null, isDraft: Boolean = false): Language =
        Language(
            tag = LanguageTag.of(tag),
            fallback = fallback,
            isDraft = isDraft,
            data = LocaleData(parent = fallback?.data ?: root, text = text),
            regions = emptyMap(),
        )

    fun languagesOf(vararg tags: String, drafts: Set<String> = emptySet()): Languages {
        val languages = tags.map { tag -> languageOf(tag = tag, isDraft = tag in drafts) }
        val matching = LanguageMatching(
            likely = "zh=Hans-CN zh-TW=Hant-TW zh-HK=Hant-HK sr=Cyrl-RS de=Latn-DE es=Latn-ES en=Latn-US pt=Latn-BR " +
                "he=Hebr-IL gsw=Latn-CH yue=Hant-HK yue-CN=Hans-CN nan=Hans-CN nan-TW=Hant-TW " +
                "az=Latn-AZ az-IR=Arab-IR azb=Arab-IR",
            aliases = "iw=he",
            matches = "gsw=de lb=de yue=zh nan=zh azb=az",
            parents = "es-MX=es-419 zh-HK=zh-Hant-HK",
        )
        return Languages(source = languages.first(), all = languages, matching = matching)
    }
}
