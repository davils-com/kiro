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
 * Whether the zeros at the end of a fraction are shown.
 *
 * @since 1.0.0
 */
public enum class TrailingZeros {
    /**
     * As many as the style asks for.
     *
     * @since 1.0.0
     */
    Auto,

    /**
     * None when the number has no fraction, so `5.00` becomes `5` and `5.50` stays.
     *
     * @since 1.0.0
     */
    StripIfInteger,
}
