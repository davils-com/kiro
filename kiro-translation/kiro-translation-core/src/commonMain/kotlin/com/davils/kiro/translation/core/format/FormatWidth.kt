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

package com.davils.kiro.translation.core.format

/**
 * How much room a text takes.
 *
 * @property key the part of a key of the data.
 * @since 1.0.0
 */
public enum class FormatWidth(internal val key: String) {
    /**
     * Written out, such as `5 Kilometer`.
     *
     * @since 1.0.0
     */
    Long("l"),

    /**
     * Abbreviated, such as `5 km`.
     *
     * @since 1.0.0
     */
    Short("s"),

    /**
     * As short as possible, such as `5km`.
     *
     * @since 1.0.0
     */
    Narrow("n"),
}
