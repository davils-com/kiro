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

package com.davils.kiro.translation.core.plural

/**
 * A plural category of CLDR. Which numbers belong to it depends on the language: German knows [One] and [Other], Arabic
 * all six.
 *
 * @property id the name of the category in CLDR and in a message, such as `few`.
 * @since 1.0.0
 */
public enum class PluralCategory(public val id: String) {
    /**
     * The category `zero`.
     *
     * @since 1.0.0
     */
    Zero("zero"),

    /**
     * The category `one`.
     *
     * @since 1.0.0
     */
    One("one"),

    /**
     * The category `two`.
     *
     * @since 1.0.0
     */
    Two("two"),

    /**
     * The category `few`.
     *
     * @since 1.0.0
     */
    Few("few"),

    /**
     * The category `many`.
     *
     * @since 1.0.0
     */
    Many("many"),

    /**
     * The category every language has, for all other numbers.
     *
     * @since 1.0.0
     */
    Other("other"),
}
