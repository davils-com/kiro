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

package com.davils.kiro.translation.core

/**
 * The bounds of what this module reads and writes. What lies beyond one is refused before any work is done with it.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The most characters of a language tag.
     *
     * @since 1.0.0
     */
    public const val MAX_TAG_LENGTH: Int = 128

    /**
     * The most languages a negotiation looks at.
     *
     * @since 1.0.0
     */
    public const val MAX_WANTED_LANGUAGES: Int = 64

    /**
     * The most digits of a [com.davils.kiro.translation.core.number.Decimal], written without an exponent.
     *
     * @since 1.0.0
     */
    public const val MAX_DECIMAL_DIGITS: Int = 100

    /**
     * The most items of a formatted list.
     *
     * @since 1.0.0
     */
    public const val MAX_LIST_ITEMS: Int = 1_000
}
