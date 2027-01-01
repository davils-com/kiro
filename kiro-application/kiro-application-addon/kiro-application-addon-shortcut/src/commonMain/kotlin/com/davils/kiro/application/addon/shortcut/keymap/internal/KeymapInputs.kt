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

package com.davils.kiro.application.addon.shortcut.keymap.internal

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides

internal class KeymapInputs(
    val own: List<ShortcutAction>,
    val contributed: List<ShortcutAction>,
    val registered: Map<Any, List<ShortcutAction>>,
    val overrides: ShortcutOverrides,
) {
    val actions: List<ShortcutAction>
        get() {
            val all = own + contributed + registered.values.flatten()
            val seen = mutableMapOf<String, MutableList<ShortcutAction>>()
            return all.filter { action ->
                val same = seen.getOrPut(action.id) { mutableListOf() }
                val isNew = same.none { known -> known.isDescribedLike(action) }
                if (isNew) same += action
                isNew
            }
        }

    fun isSameAs(other: KeymapInputs): Boolean {
        val own = actions
        val others = other.actions
        val areActionsSame = own.size == others.size && own.zip(others).all { [first, second] -> first === second }
        return areActionsSame && overrides == other.overrides
    }

    fun copy(
        contributed: List<ShortcutAction> = this.contributed,
        registered: Map<Any, List<ShortcutAction>> = this.registered,
        overrides: ShortcutOverrides = this.overrides,
    ): KeymapInputs = KeymapInputs(
        own = own,
        contributed = contributed,
        registered = registered,
        overrides = overrides,
    )

    override fun toString(): String = "KeymapInputs(own=${own.size}, contributed=${contributed.size}, $overrides)"
}
