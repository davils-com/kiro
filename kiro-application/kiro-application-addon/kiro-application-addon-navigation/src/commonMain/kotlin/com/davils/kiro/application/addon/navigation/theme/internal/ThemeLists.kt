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

package com.davils.kiro.application.addon.navigation.theme.internal

import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.ui.core.scheme.ColorScheme

private const val LIGHT: String = "kiro-light"

private const val DARK: String = "kiro-dark"

internal object ThemeLists {
    val own: List<ThemeEntry> = listOf(
        ThemeEntry(
            id = LIGHT,
            scheme = ColorScheme(name = "Light", isDark = false),
            origin = ThemeOrigin.Kiro,
        ),
        ThemeEntry(
            id = DARK,
            scheme = ColorScheme(name = "Dark", isDark = true),
            origin = ThemeOrigin.Kiro,
        ),
    )

    fun merged(given: List<ThemeEntry>, kept: List<ThemeEntry>, areOwnAllowed: Boolean): List<ThemeEntry> {
        val allowed = (given + kept).filter { entry -> areOwnAllowed || !entry.isOwn }
        val reserved = own.map(ThemeEntry::id)
        val free = allowed.filter { entry -> entry.id !in reserved }
        val ranked = free.sortedBy { entry -> entry.origin }
        val counting = ranked.associateBy(ThemeEntry::id)
        val order = compareBy<ThemeEntry> { entry -> entry.scheme.name.lowercase() }
        return own + counting.values.sortedWith(order.thenBy(ThemeEntry::id))
    }

    fun schemeOf(themes: List<ThemeEntry>, id: String?, isDark: Boolean): ColorScheme? {
        val entry = themes.firstOrNull { theme -> theme.id == id } ?: return null
        return entry.scheme.takeIf { scheme -> scheme.isDark == isDark }
    }
}
