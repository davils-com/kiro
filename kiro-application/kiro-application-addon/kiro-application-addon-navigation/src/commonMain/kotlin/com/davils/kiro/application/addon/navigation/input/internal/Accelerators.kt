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

import com.davils.kiro.application.addon.navigation.input.physicalOf
import com.davils.kiro.application.addon.navigation.input.textOf
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.Shortcut

private val arrows: Set<String> = setOf("Left", "Right", "Up", "Down")

private val symbols: Map<String, String> = mapOf("Comma" to ",", "Period" to ".")

private val accelerated: Set<String> = buildSet {
    addAll((('A'..'Z') + ('0'..'9')).map(Char::toString).toSet())
    addAll(arrows)
    addAll(symbols.keys)
}

internal fun acceleratorTextOf(shortcut: Shortcut): String? {
    val modifiers = physicalOf(modifiers = shortcut.modifiers, isApple = true)
    val isAccelerated = shortcut.key in accelerated && modifiers.isNotEmpty()
    if (!isAccelerated) return null
    val key = symbols[shortcut.key] ?: shortcut.key
    return textOf(shortcut = Shortcut(key = key, modifiers = shortcut.modifiers), isApple = true)
}

internal fun acceleratedOf(nodes: List<MenuNode>): Set<Shortcut> = nodes.flatMapTo(LinkedHashSet()) { node ->
    when (node) {
        is MenuNode.Item -> listOfNotNull(node.shortcut?.takeIf { found -> acceleratorTextOf(found) != null })
        is MenuNode.Action -> listOfNotNull(node.shortcut?.takeIf { found -> acceleratorTextOf(found) != null })
        is MenuNode.Group -> acceleratedOf(node.children)
        is MenuNode.Separator -> emptyList()
    }
}
