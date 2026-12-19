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

package com.davils.kiro.ui.components.fixture

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.annotation.DavilsInternal

private val GERMAN: String = listOf(
    "d.av.yMMMM=MMMM y",
    "d.fmt.full=EEEE, d. MMMM y",
    "d.fmt.long=d. MMMM y",
    "d.mon.f.w=" + namesOf("Januar Februar März April Mai Juni Juli August September Oktober November Dezember"),
    "d.day.f.w=" + namesOf("Sonntag Montag Dienstag Mittwoch Donnerstag Freitag Samstag"),
    "d.day.s.a=" + namesOf("So Mo Di Mi Do Fr Sa"),
    "w.first=mon",
).joinToString("\n")

private fun namesOf(names: String): String = names.replace(oldChar = ' ', newChar = '\u001F')

internal val SpokenTags: List<String> = listOf("en", "de", "fr", "es", "it", "nl", "pl", "tr", "ar")

internal fun formatsOf(tag: String, isDraftAllowed: Boolean = false): Formats = Formats(
    language = Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = GERMAN.takeIf { tag == "de" }.orEmpty()),
        regions = emptyMap(),
    ),
    isDraftAllowed = isDraftAllowed,
)
