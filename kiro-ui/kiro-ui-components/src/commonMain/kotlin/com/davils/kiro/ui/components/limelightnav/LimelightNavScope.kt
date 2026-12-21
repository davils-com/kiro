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

package com.davils.kiro.ui.components.limelightnav

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [LimelightNav] declares its items.
 *
 * @param T the type of the values that identify the items.
 * @since 1.0.0
 */
public interface LimelightNavScope<T> {
    /**
     * Declares an item of the navigation, in the order of the calls.
     *
     * @param value the value that identifies the item; the navigation shows it as chosen when it equals its
     * selection.
     * @param label the name of the item, which is its text unless it has a content of its own.
     * @param enabled whether the item can be chosen and focused.
     * @param content what the item shows in place of its label, such as an icon alone or an icon beside a text, or
     * `null` to show the label; a screen reader says the label either way.
     * @since 1.0.0
     */
    public fun item(
        value: T,
        label: String,
        enabled: Boolean = true,
        content: (@Composable RowScope.() -> Unit)? = null,
    )
}
