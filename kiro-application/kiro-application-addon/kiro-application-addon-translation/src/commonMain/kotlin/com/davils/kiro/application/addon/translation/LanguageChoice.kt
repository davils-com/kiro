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

package com.davils.kiro.application.addon.translation

import com.davils.kiro.translation.core.tag.LanguageTag

/**
 * What a user chose for the language and the formats of an application.
 *
 * Immutable and thread-safe.
 *
 * @property language the language, or `null` to follow the system.
 * @property region the region whose formats are used, such as `DE`, or `null` to follow the system.
 * @since 1.0.0
 */
public class LanguageChoice(public val language: LanguageTag? = null, public val region: String? = null) {
    override fun equals(other: Any?): Boolean =
        other is LanguageChoice && language == other.language && region == other.region

    override fun hashCode(): Int = (language to region).hashCode()

    override fun toString(): String = "LanguageChoice(language=${language ?: "system"}, region=${region ?: "system"})"
}
