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

package com.davils.kiro.ui.code.highlight

/**
 * Where in a line a part of a language may start.
 *
 * @since 1.0.0
 */
public enum class RegionStart {
    /**
     * Anywhere between two words.
     *
     * @since 1.0.0
     */
    Anywhere,

    /**
     * At the start of the line or after a space.
     *
     * @since 1.0.0
     */
    AfterSpace,

    /**
     * Before anything else in the line but spaces.
     *
     * @since 1.0.0
     */
    LineStart,
}
