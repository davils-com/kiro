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

package com.davils.kiro.translation.core.number

/**
 * How a currency is written.
 *
 * @since 1.0.0
 */
public enum class CurrencyDisplay {
    /**
     * Its symbol in the language, such as `€` or `US$`.
     *
     * @since 1.0.0
     */
    Symbol,

    /**
     * Its shortest symbol, such as `$`, which several currencies share.
     *
     * @since 1.0.0
     */
    NarrowSymbol,

    /**
     * Its code of ISO 4217, such as `USD`.
     *
     * @since 1.0.0
     */
    Code,

    /**
     * Its name in the plural form of the amount, such as `US-Dollar`.
     *
     * @since 1.0.0
     */
    Name,

    /**
     * Not at all.
     *
     * @since 1.0.0
     */
    Hidden,
}
