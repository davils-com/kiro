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

package com.davils.kiro.application.addon.navigation.widget

import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.entries

private val lucideByName: Map<String, IconGraphic> by lazy {
    Lucide.entries.associate { entry -> entry.icon.name to entry.icon }
}

/**
 * Turns the [IconKey] of a menu node into the graphic a menu draws.
 *
 * Must be thread-safe and free of side effects; a key it does not know resolves to `null`, and the node is shown
 * without an icon.
 *
 * @since 1.0.0
 */
public fun interface IconResolver {
    /**
     * Returns the graphic of [key].
     *
     * @param key the key of the icon.
     * @return the graphic, or `null` when [key] names none.
     * @since 1.0.0
     */
    public fun resolve(key: IconKey): IconGraphic?

    /**
     * Holds the resolvers Kiro offers.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Resolves a key by the name of a Lucide icon, such as `IconKey("server")`; the catalog of Lucide is read once,
         * on the first key.
         *
         * @since 1.0.0
         */
        public val Lucide: IconResolver = IconResolver { key -> lucideByName[key.name] }

        /**
         * Resolves no key, for menus without icons.
         *
         * @since 1.0.0
         */
        public val None: IconResolver = IconResolver { _ -> null }
    }
}
