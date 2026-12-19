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
 * Which numbers show their sign.
 *
 * @since 1.0.0
 */
public enum class SignDisplay {
    /**
     * Negative numbers, negative zero among them.
     *
     * @since 1.0.0
     */
    Auto,

    /**
     * Every number.
     *
     * @since 1.0.0
     */
    Always,

    /**
     * Every number except zero.
     *
     * @since 1.0.0
     */
    ExceptZero,

    /**
     * Negative numbers, but not a negative zero.
     *
     * @since 1.0.0
     */
    Negative,

    /**
     * None.
     *
     * @since 1.0.0
     */
    Never,
}
