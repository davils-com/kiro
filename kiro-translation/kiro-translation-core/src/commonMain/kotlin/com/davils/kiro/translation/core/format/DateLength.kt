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
 * How long a date is written.
 *
 * @since 1.0.0
 */
public enum class DateLength {
    /**
     * Written out, such as `31. Dezember 2026`.
     *
     * @since 1.0.0
     */
    Long,

    /**
     * Abbreviated, such as `31. Dez. 2026`.
     *
     * @since 1.0.0
     */
    Medium,

    /**
     * In digits, such as `31.12.26`.
     *
     * @since 1.0.0
     */
    Short,
}
