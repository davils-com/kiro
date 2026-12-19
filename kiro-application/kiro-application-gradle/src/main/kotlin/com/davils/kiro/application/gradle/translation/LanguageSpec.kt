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

package com.davils.kiro.application.gradle.translation

import org.gradle.api.Named
import org.gradle.api.provider.Property

/**
 * A language of the translations.
 *
 * @since 1.0.0
 */
public abstract class LanguageSpec : Named {
    /**
     * The tag of the language it takes missing texts from. Without one it is the wider language of the tag, such as
     * `de` for `de-AT`, or one its speakers understand according to CLDR, such as `de` for `gsw`.
     *
     * @since 1.0.0
     */
    public abstract val fallback: Property<String>

    /**
     * Whether the translation is not reviewed yet. A draft may lack texts, and an application shows it only when it
     * allows drafts; `false` by default.
     *
     * @since 1.0.0
     */
    public abstract val draft: Property<Boolean>

    /**
     * The name of the language in itself, such as `Boarisch`, which a list of the languages shows. Without one it is
     * the name CLDR has, or the English one of the registry of IANA for a language CLDR does not know.
     *
     * @since 1.0.0
     */
    public abstract val displayName: Property<String>

    /**
     * Whether its files hold only the texts in which it differs from its fallback, as [TranslationSpec.dialect] sets
     * it.
     *
     * @since 1.0.0
     */
    public abstract val dialect: Property<Boolean>

    init {
        draft.convention(false)
        dialect.convention(false)
    }
}
