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

package com.davils.kiro.ui.components.listbox

import androidx.compose.runtime.Composable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The scope in which the content of a [Listbox] declares its options, its groups and its slots.
 *
 * @param T the type of the values of the options.
 * @since 1.0.0
 */
public interface ListboxScope<T> {
    /**
     * Adds an option to the listbox, in the order of the calls.
     *
     * @param value the value of the option; the listbox shows it as chosen while its selection holds the value.
     * @param label the text of the option, which the typed letters are matched against.
     * @param enabled whether the option can be chosen and focused.
     * @param description a second line below the text, or `null` for none.
     * @param icon the icon before the text, or `null` for none.
     * @param shortcut the keyboard shortcut shown at the end of the option, or `null` for none.
     * @since 1.0.0
     */
    public fun option(
        value: T,
        label: String,
        enabled: Boolean = true,
        description: String? = null,
        icon: IconGraphic? = null,
        shortcut: String? = null,
    )

    /**
     * Adds a label to the listbox, followed by the options that [content] declares.
     *
     * @param label the label of the group.
     * @param content declares the options of the group.
     * @since 1.0.0
     */
    public fun group(label: String, content: ListboxScope<T>.() -> Unit)

    /**
     * Replaces the indicator that marks a chosen option, by default the icon of the style; the last call wins.
     *
     * @param content the indicator, shown at the end of every chosen option.
     * @since 1.0.0
     */
    public fun indicator(content: @Composable () -> Unit)

    /**
     * Replaces what the listbox shows while it has no options, by default the empty text of the style; the last call
     * wins.
     *
     * @param content the content shown in place of the options.
     * @since 1.0.0
     */
    public fun empty(content: @Composable () -> Unit)
}
