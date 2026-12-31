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

package com.davils.kiro.application.addon.navigation.widget.internal

import com.davils.kiro.application.addon.navigation.menu.MenuMark
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.icons.IconGraphic

internal class MarkedEntry(
    private val key: String,
    private val label: String,
    private val icon: IconGraphic?,
    private val shortcut: String?,
    private val isEnabled: Boolean,
    private val isOn: Boolean,
    private val onChoose: () -> Unit,
) {
    fun addTo(scope: MenuScope, mark: MenuMark?) {
        when (mark) {
            MenuMark.Check -> {
                scope.checkbox(
                    label = label,
                    checked = isOn,
                    onCheckedChange = { _ -> onChoose() },
                    enabled = isEnabled,
                    icon = icon,
                    shortcut = shortcut,
                    key = key,
                )
            }

            MenuMark.Choice -> {
                scope.radio(
                    label = label,
                    value = key,
                    selected = key.takeIf { isOn }.orEmpty(),
                    onSelect = { _ -> onChoose() },
                    enabled = isEnabled,
                    icon = icon,
                    shortcut = shortcut,
                )
            }

            null -> {
                scope.item(
                    label = label,
                    onClick = onChoose,
                    enabled = isEnabled,
                    icon = icon,
                    shortcut = shortcut,
                    key = key,
                )
            }
        }
    }

    override fun toString(): String = "MarkedEntry($key, enabled=$isEnabled, on=$isOn)"
}
