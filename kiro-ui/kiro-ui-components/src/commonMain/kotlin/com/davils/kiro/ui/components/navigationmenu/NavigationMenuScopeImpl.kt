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

package com.davils.kiro.ui.components.navigationmenu

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menu.MenuScopeImpl

internal class NavigationMenuScopeImpl : NavigationMenuScope {
    private val collected = mutableListOf<NavigationEntry>()

    val entries: List<NavigationEntry> get() = collected.toList()

    override fun item(label: String, width: Dp?, key: Any?, content: @Composable ColumnScope.() -> Unit) {
        collected += NavigationEntry(
            key = key ?: label,
            label = label,
            content = content,
            onClick = null,
            isActive = false,
            width = width,
        )
    }

    override fun link(label: String, onClick: () -> Unit, isActive: Boolean, key: Any?) {
        collected += NavigationEntry(
            key = key ?: label,
            label = label,
            content = null,
            onClick = onClick,
            isActive = isActive,
        )
    }

    override fun menu(label: String, key: Any?, content: MenuScope.() -> Unit) {
        collected += NavigationEntry(
            key = key ?: label,
            label = label,
            content = null,
            onClick = null,
            isActive = false,
            menu = MenuScopeImpl().apply(content).entries,
        )
    }
}
