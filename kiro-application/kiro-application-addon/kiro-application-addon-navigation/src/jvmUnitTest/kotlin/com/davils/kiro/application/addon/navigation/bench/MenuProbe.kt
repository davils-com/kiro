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

package com.davils.kiro.application.addon.navigation.bench

import com.davils.kiro.ui.components.menu.MenuItemVariant
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.icons.IconGraphic

internal class MenuProbe : MenuScope {
    private val found: MutableMap<String, Boolean> = mutableMapOf()

    val enabled: Set<String> get() = found.filterValues { isEnabled -> isEnabled }.keys.toSet()

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
    ) {
        found[label] = enabled
    }

    override fun item(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        variant: MenuItemVariant,
        isInset: Boolean,
        key: Any,
    ) {
        found[label] = enabled
    }

    override fun checkbox(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
    ) {
        found[label] = enabled
    }

    override fun checkbox(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
        key: Any,
    ) {
        found[label] = enabled
    }

    override fun <T> radio(
        label: String,
        value: T,
        selected: T,
        onSelect: (T) -> Unit,
        enabled: Boolean,
        icon: IconGraphic?,
        shortcut: String?,
        isInset: Boolean,
    ) {
        found[label] = enabled
    }

    override fun label(text: String, isInset: Boolean) = Unit

    override fun separator() = Unit

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        content: MenuScope.() -> Unit,
    ) {
        content()
    }

    override fun sub(
        label: String,
        icon: IconGraphic?,
        enabled: Boolean,
        variant: MenuItemVariant,
        isInset: Boolean,
        key: Any,
        content: MenuScope.() -> Unit,
    ) {
        content()
    }
}
