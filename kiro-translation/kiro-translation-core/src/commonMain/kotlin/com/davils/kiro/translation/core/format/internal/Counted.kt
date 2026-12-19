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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.core.format.internal

import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.plural.PluralCategory
import com.davils.kore.core.annotation.DavilsInternal

internal class Counted(private val data: LocaleData) {
    fun find(prefix: String, category: PluralCategory): String? =
        data.find("$prefix.${category.id}") ?: data.find("$prefix.${PluralCategory.Other.id}")
}
