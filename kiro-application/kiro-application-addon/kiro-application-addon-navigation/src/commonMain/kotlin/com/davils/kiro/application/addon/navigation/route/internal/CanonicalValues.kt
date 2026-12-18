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

package com.davils.kiro.application.addon.navigation.route.internal

import com.davils.kore.core.identity.Uuid

private const val TRUE: String = "true"
private const val FALSE: String = "false"

internal fun canonicalInt(text: String): Int? {
    val value = text.toIntOrNull() ?: return null
    return value.takeIf { value.toString() == text }
}

internal fun canonicalLong(text: String): Long? {
    val value = text.toLongOrNull() ?: return null
    return value.takeIf { value.toString() == text }
}

internal fun canonicalBoolean(text: String): Boolean? {
    if (text == TRUE) return true
    return false.takeIf { text == FALSE }
}

internal fun canonicalUuid(text: String): Uuid? {
    val value = Uuid.parseOrNull(text) ?: return null
    return value.takeIf { value.toString() == text }
}

internal fun boundedText(text: String, maxLength: Int): String? = text.takeIf { text.length <= maxLength }
