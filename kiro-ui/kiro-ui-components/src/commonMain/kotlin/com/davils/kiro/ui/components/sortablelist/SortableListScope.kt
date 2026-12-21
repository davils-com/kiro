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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [SortableList] declares its rows and its groups.
 *
 * @since 1.0.0
 */
public interface SortableListScope {
    /**
     * Adds a row to the list, in the order of the calls.
     *
     * @param key identifies the row among all rows, stable while it moves, such as the id of its entry.
     * @param label the name of the row, which its handle and the announcements say.
     * @param enabled whether the row can be picked up and moved.
     * @param content the content of the row beside its handle.
     * @since 1.0.0
     */
    public fun item(key: Any, label: String, enabled: Boolean = true, content: @Composable () -> Unit)

    /**
     * Adds a label to the list, followed by the rows that [content] declares. A row moves within its group only.
     *
     * @param label the label of the group.
     * @param content declares the rows of the group.
     * @since 1.0.0
     */
    public fun group(label: String, content: SortableListScope.() -> Unit)
}
