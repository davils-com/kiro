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

package com.davils.kiro.application.addon.translation.internal

import com.davils.kiro.translation.core.tag.LanguageTag
import java.util.Locale

internal actual fun systemLocale(): SystemLocale {
    val shown = Locale.getDefault(Locale.Category.DISPLAY)
    val formatted = Locale.getDefault(Locale.Category.FORMAT)
    val tag = LanguageTag.ofOrNull(shown.toLanguageTag())
    val region = formatted.country.ifEmpty { null }
    return SystemLocale(languages = listOfNotNull(tag), region = region, reported = null)
}
