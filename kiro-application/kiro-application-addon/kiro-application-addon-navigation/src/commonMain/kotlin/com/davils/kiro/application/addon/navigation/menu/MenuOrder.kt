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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kaddon.core.extension.Extension

/**
 * The order of what other addons add to a menu through
 * [MenuEntries][com.davils.kiro.application.addon.navigation.MenuEntries].
 *
 * The menus of the configuration come first in any case, then those with a lower order of their extension.
 *
 * @since 1.0.0
 */
public enum class MenuOrder {
    /**
     * The addons follow each other as they were installed, so one that is loaded again comes last.
     *
     * @since 1.0.0
     */
    Installed,

    /**
     * The addons follow each other by their ids, so an entry has the same place after its addon was loaded again.
     *
     * @since 1.0.0
     */
    ById,
    ;

    internal fun menusOf(extensions: List<Extension<Menu>>): List<Menu> {
        val byId = compareBy<Extension<Menu>>({ found -> found.order }, { found -> "${found.addon}" })
        val ordered = extensions.takeIf { this == Installed } ?: extensions.sortedWith(byId)
        return ordered.map { extension -> extension.value }
    }
}
