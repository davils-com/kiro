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

internal class TableOfContentsScopeImpl<T> : TableOfContentsScope<T> {
    private val collected = mutableListOf<TableOfContentsEntry<T>>()

    val entries: List<TableOfContentsEntry<T>> get() = collected.toList()

    override fun entry(key: T, level: Int, content: @Composable () -> Unit) {
        collected += TableOfContentsEntry(key = key, level = level, content = content)
    }
}
