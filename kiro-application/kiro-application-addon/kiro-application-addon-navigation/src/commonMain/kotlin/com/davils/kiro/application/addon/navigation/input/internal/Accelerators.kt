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

import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcutText

private val arrows: Set<String> = setOf("Left", "Right", "Up", "Down")

private val signs: Set<String> = setOf("Comma", "Period")

private val accelerated: Set<String> = buildSet {
    addAll((('A'..'Z') + ('0'..'9')).map(Char::toString).toSet())
    addAll(arrows)
    addAll(signs)
}

internal fun acceleratorTextOf(binding: KeySequence): String? {
    val single = binding.shortcuts.singleOrNull() ?: return null
    val isAccelerated = single.key in accelerated && single.modifiers.isNotEmpty()
    return textOf(single).takeIf { isAccelerated }
}

internal fun acceleratedOf(
    nodes: List<MenuNode>,
    runner: ShortcutRunner?,
    bindingOf: (ShortcutAction) -> KeySequence?,
): Set<KeySequence> = nodes.flatMapTo(LinkedHashSet()) { node ->
    when (node) {
        is MenuNode.Item -> listOfNotNull(acceleratedOf(node, bindingOf)).filter { node.isEnabled }
        is MenuNode.Action -> listOfNotNull(acceleratedOf(node, bindingOf)).filter { node.isEnabled }
        is MenuNode.Command -> listOfNotNull(acceleratedOf(node, bindingOf)).filter { runner.canRun(node) }
        is MenuNode.Group -> acceleratedOf(nodes = node.children, runner = runner, bindingOf = bindingOf)
        is MenuNode.Separator -> emptyList()
    }
}

internal fun shortcutOf(node: MenuNode): ShortcutAction? = when (node) {
    is MenuNode.Item -> node.shortcut
    is MenuNode.Action -> node.shortcut
    is MenuNode.Command -> node.action
    is MenuNode.Group, is MenuNode.Separator -> null
}

private fun ShortcutRunner?.canRun(node: MenuNode.Command): Boolean = this?.canRun(node.action) == true

private fun acceleratedOf(node: MenuNode, bindingOf: (ShortcutAction) -> KeySequence?): KeySequence? {
    val binding = shortcutOf(node)?.let(bindingOf)
    return binding?.takeIf { found -> acceleratorTextOf(found) != null }
}

private fun textOf(single: Shortcut): String {
    val shown = shortcutText(single, KeyPlatform.MacOs)
    if (single.key !in arrows) return shown
    val key = shortcutText(shortcut(single.key), KeyPlatform.MacOs)
    return shown.removeSuffix(key) + single.key
}
