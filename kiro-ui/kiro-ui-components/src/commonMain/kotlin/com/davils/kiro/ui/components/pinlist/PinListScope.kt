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

package com.davils.kiro.ui.components.pinlist

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [PinList] declares its rows.
 *
 * @param T the type of the values that identify the rows.
 * @since 1.0.0
 */
public interface PinListScope<T : Any> {
    /**
     * Adds a row to the list, in the order of the calls; pinned rows keep that order among themselves.
     *
     * @param value identifies the row; the list shows it as pinned while its pinned set holds the value.
     * @param label the name of the row, which its button and the announcements say.
     * @param enabled whether the row can be pinned and unpinned.
     * @param content the content of the row beside its button.
     * @since 1.0.0
     */
    public fun item(value: T, label: String, enabled: Boolean = true, content: @Composable () -> Unit)
}
