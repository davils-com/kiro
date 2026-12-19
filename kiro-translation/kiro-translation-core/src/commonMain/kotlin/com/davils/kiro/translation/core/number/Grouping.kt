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
 * When the digits of a number are grouped, as in `1.000`.
 *
 * @since 1.0.0
 */
public enum class Grouping {
    /**
     * As the language does it: Spanish and Polish group from five digits on.
     *
     * @since 1.0.0
     */
    Auto,

    /**
     * Every group, from four digits on.
     *
     * @since 1.0.0
     */
    Always,

    /**
     * From five digits on, so that the first group has at least two digits.
     *
     * @since 1.0.0
     */
    Min2,

    /**
     * Never.
     *
     * @since 1.0.0
     */
    Never,
}
