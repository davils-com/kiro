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

internal class BottomNavigationScopeImpl<T> : BottomNavigationScope<T> {
    private val collected = mutableListOf<BottomNavigationEntry<T>>()

    val entries: List<BottomNavigationEntry<T>> get() = collected.toList()

    override fun item(
        value: T,
        label: String,
        enabled: Boolean,
        badge: (@Composable () -> Unit)?,
        icon: @Composable () -> Unit,
    ) {
        collected += BottomNavigationEntry(
            value = value,
            label = label,
            isEnabled = enabled,
            badge = badge,
            icon = icon,
        )
    }
}
