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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.ViolationCodes
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KProperty

internal fun isLine(text: String): Boolean {
    val isShown = text.isNotBlank() && text.none(Char::isISOControl)
    return isShown && text.length <= Limits.MAX_TEXT_LENGTH
}

internal fun ValidationScope.line(property: KProperty<*>, text: String?) {
    val isValid = text == null || isLine(text)
    if (isValid) return
    fail(
        property,
        "must be one line of at most ${Limits.MAX_TEXT_LENGTH} characters and not blank",
        ViolationCodes.INVALID_TEXT,
    )
}
