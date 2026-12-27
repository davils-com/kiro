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

package com.davils.kiro.ui.components.buttongroup

import androidx.compose.runtime.Composable

/**
 * Collects the items of a [ButtonGroup].
 *
 * @since 1.0.0
 */
public interface ButtonGroupScope {
    /**
     * Adds an item to the group, after the items added before it.
     *
     * @param key identifies the item among the others while they change, or `null` for an item that is known by its
     * place.
     * @param content the item, such as a button, a toggle or a [ButtonGroupText].
     * @since 1.0.0
     */
    public fun item(key: Any? = null, content: @Composable () -> Unit)
}
