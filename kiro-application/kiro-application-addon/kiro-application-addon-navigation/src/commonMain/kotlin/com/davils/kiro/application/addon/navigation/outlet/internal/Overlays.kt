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

package com.davils.kiro.application.addon.navigation.outlet.internal

import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter

internal suspend fun dismiss(pages: PageRouter, entry: Entry): NavigationResult? {
    val entries = pages.stack.value.entries
    val index = entries.indexOf(entry)
    val below = entries.getOrNull(index - 1) ?: return null
    return when (index == entries.lastIndex) {
        true -> pages.back()
        false -> pages.backTo(below.id)
    }
}

internal fun keyOf(entry: Entry): String = keyOf(entry.id)

internal fun keyOf(id: EntryId): String = id.value.toString()
