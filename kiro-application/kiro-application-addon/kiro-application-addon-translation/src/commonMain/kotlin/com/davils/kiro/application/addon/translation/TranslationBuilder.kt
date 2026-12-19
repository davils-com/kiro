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

import com.davils.kiro.translation.core.locale.Languages
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the addon [Translation].
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TranslationBuilder internal constructor() : ValidatingBuilder<TranslationConfiguration>() {
    private var languages: Languages? = null

    override val subject: String get() = "translation"

    /**
     * Whether the application speaks languages whose translation was not reviewed yet; `false` by default.
     *
     * @since 1.0.0
     */
    public var isDraftAllowed: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Sets the languages of the application. Required.
     *
     * @param languages the languages the Gradle plugin of Kiro generated from the translations, such as
     *   `ShopLanguages`.
     * @since 1.0.0
     */
    public fun languages(languages: Languages) {
        checkOpen()
        this.languages = languages
    }

    override fun assemble(): TranslationConfiguration =
        TranslationConfiguration(offered = languages, isDraftAllowed = isDraftAllowed)
}
