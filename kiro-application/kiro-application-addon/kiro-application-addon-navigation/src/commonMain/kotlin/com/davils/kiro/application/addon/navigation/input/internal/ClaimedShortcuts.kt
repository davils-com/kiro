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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kiro.application.addon.navigation.menu.Shortcut

internal val LocalClaimedShortcuts: ProvidableCompositionLocal<ClaimedShortcuts?> = staticCompositionLocalOf { null }

internal class ClaimedShortcuts {
    private val claims: MutableMap<Any, Set<Shortcut>> = mutableMapOf()

    fun claim(owner: Any, shortcuts: Set<Shortcut>) {
        claims[owner] = shortcuts
    }

    fun release(owner: Any) {
        val _ = claims.remove(owner)
    }

    operator fun contains(shortcut: Shortcut): Boolean = claims.values.any { claimed -> shortcut in claimed }

    override fun toString(): String = "ClaimedShortcuts(owners=${claims.size})"
}
