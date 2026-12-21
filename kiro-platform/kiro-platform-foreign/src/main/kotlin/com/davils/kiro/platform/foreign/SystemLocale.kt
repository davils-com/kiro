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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The languages and the region of the formats that a system names, read anew from the system and never from the
 * defaults of the JVM.
 *
 * @property languages the tags of the languages as the system names them, the preferred first.
 * @property region the region of the formats, such as `DE`, or `null` when the system names none.
 * @constructor Holds what the system named.
 * @since 1.0.0
 */
@DavilsInternal
public class SystemLocale(public val languages: List<String>, public val region: String?) {
    /**
     * Compares the languages and the region.
     *
     * @param other the other locale.
     * @return whether both name the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is SystemLocale && other.languages == languages && other.region == region

    /**
     * Hashes the languages and the region.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(languages, region).hashCode()

    /**
     * Shows the number of languages, never a language.
     *
     * @return the locale as text.
     * @since 1.0.0
     */
    override fun toString(): String = "SystemLocale(languages=${languages.size})"
}
