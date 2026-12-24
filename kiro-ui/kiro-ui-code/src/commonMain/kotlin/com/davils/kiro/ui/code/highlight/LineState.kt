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

import kotlin.jvm.JvmInline

/**
 * What a line of code leaves open for the next one, such as a comment that did not end yet.
 *
 * Only the [CodeLanguage] that made a state knows what it means.
 *
 * @property value the state as the language wrote it, empty when nothing is open.
 * @since 1.0.0
 */
@JvmInline
public value class LineState(public val value: String) {
    /**
     * Holds the state before the first line.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Nothing is open, as before the first line.
         *
         * @since 1.0.0
         */
        public val Start: LineState = LineState("")
    }
}
