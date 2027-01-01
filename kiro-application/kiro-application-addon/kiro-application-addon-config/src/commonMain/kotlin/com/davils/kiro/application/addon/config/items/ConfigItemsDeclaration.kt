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

package com.davils.kiro.application.addon.config.items

import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.store.OnNewer

/**
 * The [ConfigItems] of a definition with the folder they lie in, made with [itemsOf] or
 * [com.davils.kiro.application.addon.config.ConfigBuilder.items].
 *
 * Immutable and thread-safe.
 *
 * @param T the type of the model.
 * @property declaration how each text is opened: without profiles, and only for reading where a newer version of the
 * application wrote it.
 * @property directory the name of the folder.
 * @since 1.0.0
 */
public class ConfigItemsDeclaration<T> internal constructor(
    public val declaration: ConfigDeclaration<T>,
    public val directory: String,
) {
    /**
     * Shows the id of the definition and the folder.
     *
     * @return the declaration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ConfigItemsDeclaration(${declaration.definition.id}, $directory)"
}

/**
 * Declares [ConfigItems], such as for a part of Kiro that keeps several texts.
 *
 * @param T the type of the model.
 * @param definition the definition of each item, a top-level value.
 * @param directory the name of the folder, a lower-case kebab name.
 * @return the declaration.
 * @since 1.0.0
 */
public fun <T> itemsOf(definition: ConfigDefinition<T>, directory: String): ConfigItemsDeclaration<T> {
    val declaration = configurationOf(definition) {
        isProfiled = false
        onNewer = OnNewer.ReadOnly
    }
    return ConfigItemsDeclaration(declaration = declaration, directory = directory)
}
