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

package com.davils.kiro.translation.core.tag

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * An extension of a language tag, such as `u-nu-arab`, which asks for Arabic digits.
 *
 * Immutable and thread-safe.
 *
 * @property singleton the letter or digit that names the extension, in lower case, such as `u` for Unicode locales.
 * @param subtags the subtags of the extension, in lower case.
 * @since 1.0.0
 */
public class TagExtension internal constructor(public val singleton: Char, subtags: List<String>) {
    /**
     * The subtags of the extension, in lower case.
     *
     * @since 1.0.0
     */
    public val subtags: List<String> = subtags.immutableList()

    override fun equals(other: Any?): Boolean =
        other is TagExtension && singleton == other.singleton && subtags == other.subtags

    override fun hashCode(): Int = (singleton to subtags).hashCode()

    override fun toString(): String = "$singleton-${subtags.joinToString("-")}"
}
