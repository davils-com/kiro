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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [TableOfContents] declares its entries.
 *
 * @param T the type of the keys that identify the sections.
 * @since 1.0.0
 */
public interface TableOfContentsScope<T> {
    /**
     * Declares the entry of a section, in the order of the calls.
     *
     * @param key the key of the section the entry leads to.
     * @param level the level of the heading of the section, from `1` for the first level; every level below it moves
     * the entry in by the indent of the style.
     * @param content the content of the entry, usually the text of the heading.
     * @since 1.0.0
     */
    public fun entry(key: T, level: Int = 1, content: @Composable () -> Unit)
}
