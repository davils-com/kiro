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

package com.davils.kiro.application.addon.navigation.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.core.addon.FollowedAddon
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

internal class FollowedKeymap(context: AddonContext, private val find: () -> Keymap?) {
    private val followed: FollowedAddon<Keymap> =
        FollowedAddon(context = context, addon = Shortcuts.id, name = CONSUMER, find = find)
    private var shown: Keymap? by mutableStateOf(null)

    val keymaps: StateFlow<Keymap?> = followed.values

    val current: Keymap? get() = shown ?: find()

    fun follow(scope: CoroutineScope): Boolean = followed.follow(scope) { found -> shown = found }

    override fun toString(): String = "FollowedKeymap(isFound=${keymaps.value != null})"

    private companion object {
        const val CONSUMER: String = "kiro.navigation.keymap"
    }
}
