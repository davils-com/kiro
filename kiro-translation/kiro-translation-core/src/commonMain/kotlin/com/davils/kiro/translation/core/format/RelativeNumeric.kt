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
 * Whether a near time is written in words.
 *
 * @since 1.0.0
 */
public enum class RelativeNumeric {
    /**
     * In words where the language has some, such as `gestern`.
     *
     * @since 1.0.0
     */
    Auto,

    /**
     * Always as a number, such as `vor 1 Tag`.
     *
     * @since 1.0.0
     */
    Always,
}
