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

package com.davils.kiro.ui.components.bottomnavigation

import androidx.compose.runtime.Composable

/**
 * The scope in which the content of a [BottomNavigation] declares its destinations.
 *
 * @param T the type of the values that identify the destinations.
 * @since 1.0.0
 */
public interface BottomNavigationScope<T> {
    /**
     * Declares a destination of the navigation, in the order of the calls.
     *
     * @param value the value that identifies the destination; the navigation shows it as chosen when it equals its
     * selection.
     * @param label the label below the icon, which also names the destination.
     * @param enabled whether the destination can be chosen and focused.
     * @param badge a mark at the top end corner of the icon, such as a count of what is new, or `null` for none.
     * @param icon the icon of the destination.
     * @since 1.0.0
     */
    public fun item(
        value: T,
        label: String,
        enabled: Boolean = true,
        badge: (@Composable () -> Unit)? = null,
        icon: @Composable () -> Unit,
    )
}
