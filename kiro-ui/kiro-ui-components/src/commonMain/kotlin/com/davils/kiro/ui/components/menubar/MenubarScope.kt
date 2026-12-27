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

package com.davils.kiro.ui.components.menubar

import com.davils.kiro.ui.components.menu.MenuScope

/**
 * The scope in which the menus of a [Menubar] are declared.
 *
 * @since 1.0.0
 */
public interface MenubarScope {
    /**
     * Adds a menu to the end of the menubar.
     *
     * @param label the text of the trigger of the menu.
     * @param enabled whether the menu can be opened.
     * @param key identifies the menu among the others while they change, or `null` to go by its label.
     * @param content declares the entries of the menu.
     * @since 1.0.0
     */
    public fun menu(label: String, enabled: Boolean = true, key: Any? = null, content: MenuScope.() -> Unit)
}
