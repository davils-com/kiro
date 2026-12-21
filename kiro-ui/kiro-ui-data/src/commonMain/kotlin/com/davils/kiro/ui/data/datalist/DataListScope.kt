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

package com.davils.kiro.ui.data.datalist

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [DataList] declares its pairs.
 *
 * @since 1.0.0
 */
public interface DataListScope {
    /**
     * Declares a pair of the list, in the order of the calls.
     *
     * @param label the label of the pair, which says what the value is.
     * @param value the value of the pair: a text, a badge, a link or anything else.
     * @since 1.0.0
     */
    public fun item(label: @Composable () -> Unit, value: @Composable () -> Unit)

    /**
     * Declares a pair with a text as its label.
     *
     * @param label the label of the pair, which says what the value is.
     * @param value the value of the pair: a text, a badge, a link or anything else.
     * @since 1.0.0
     */
    public fun item(label: String, value: @Composable () -> Unit)

    /**
     * Declares a pair of two texts.
     *
     * @param label the label of the pair, which says what the value is.
     * @param value the value of the pair.
     * @since 1.0.0
     */
    public fun item(label: String, value: String)
}
