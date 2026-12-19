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

package com.davils.kiro.translation.data

/**
 * A record of the registry of language subtags of IANA.
 *
 * Immutable and thread-safe.
 *
 * @property kind its kind.
 * @property value the subtag or the whole tag, such as `de`.
 * @property description its first description, in English.
 * @property isDeprecated whether it must not be used any more.
 * @property preferred the subtag or tag to use in its place, or `null` for none.
 * @property prefixes the tags a variant or an extended language belongs behind, empty for any.
 * @property suppressedScript the script a language is not written with explicitly, such as `Latn` for `de`, or `null`.
 * @since 1.0.0
 */
public class Subtag internal constructor(
    public val kind: SubtagKind,
    public val value: String,
    public val description: String,
    public val isDeprecated: Boolean,
    public val preferred: String?,
    public val prefixes: List<String>,
    public val suppressedScript: String?,
) {
    override fun toString(): String = "Subtag(kind=$kind, value=$value, isDeprecated=$isDeprecated)"
}
