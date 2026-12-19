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
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of the addon [Translation], as [TranslationBuilder] describes it.
 *
 * Immutable and thread-safe.
 *
 * @param offered the languages, or `null` when the description names none, which is refused.
 * @property isDraftAllowed whether the application speaks languages whose translation was not reviewed.
 * @since 1.0.0
 */
public class TranslationConfiguration internal constructor(
    private val offered: Languages?,
    public val isDraftAllowed: Boolean,
) : Validatable {
    /**
     * The languages of the application.
     *
     * @since 1.0.0
     */
    public val languages: Languages get() = checkNotNull(offered) { "A validated description has languages" }

    override fun ValidationScope.validate() {
        if (offered == null) fail(::offered, "must be set with languages(…)", ViolationCodes.MISSING_LANGUAGES)
    }

    override fun toString(): String = "TranslationConfiguration(languages=${offered?.run { all.size } ?: 0}, " +
        "isDraftAllowed=$isDraftAllowed)"
}
