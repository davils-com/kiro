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

package com.davils.kiro.application.addon.translation

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.Languages
import kotlinx.coroutines.flow.StateFlow

/**
 * The language an application speaks and the way to change it; the instance of the addon [Translation].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Translator {
    /**
     * The languages of the application.
     *
     * @since 1.0.0
     */
    public val languages: Languages

    /**
     * The languages a user can choose, which are those of [languages] without the drafts, unless the application allows
     * them.
     *
     * @since 1.0.0
     */
    public val choices: List<Language>

    /**
     * The language and the formats of now.
     *
     * @since 1.0.0
     */
    public val formats: StateFlow<Formats>

    /**
     * What the user chose.
     *
     * @since 1.0.0
     */
    public val choice: StateFlow<LanguageChoice>

    /**
     * Whether an administrator enforces the language, so that a menu for it is shown disabled.
     *
     * A policy that comes or goes is told within seconds, also when it holds the value the user chose.
     *
     * @since 1.0.0
     */
    public val enforcement: StateFlow<Boolean>

    /**
     * Changes the language or the region, and keeps the choice where an addon keeps it.
     *
     * A language the application does not offer is kept as it is and leads to the one that suits it best.
     *
     * @param choice the choice.
     * @return whether it changed; `false` when a value is enforced or could not be kept.
     * @since 1.0.0
     */
    public suspend fun choose(choice: LanguageChoice): Boolean
}
