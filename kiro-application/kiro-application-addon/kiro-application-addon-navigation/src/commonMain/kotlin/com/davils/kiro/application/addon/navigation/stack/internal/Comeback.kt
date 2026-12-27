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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId

internal class Comeback(
    private val covered: Set<EntryId>,
    private val anchor: EntryId?,
    private val covers: Set<EntryId>,
) {
    fun keptOf(entries: List<Entry>): List<Entry>? {
        val lowest = entries.indexOfFirst { entry -> entry.id == anchor }
        val highest = entries.indexOfLast { entry -> entry.id in covered }
        return entries.take(highest.coerceAtLeast(lowest) + 1).takeIf { lowest >= 0 }
    }

    fun isCover(entry: Entry): Boolean = entry.id in covers
}
