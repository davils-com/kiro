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

package com.davils.kiro.application.addon.navigation.widget.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeymap
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.keymap.Keymap

@Composable
internal fun altLetters(): Set<Char> {
    val keymap = LocalKeymap.current ?: return emptySet()
    val revision by keymap.revision.collectAsState()
    return remember(keymap, revision) { altLettersOf(keymap) }
}

private fun altLettersOf(keymap: Keymap): Set<Char> {
    val bindings = keymap.actions.value.flatMap(keymap::bindingsOf)
    return bindings.mapNotNullTo(LinkedHashSet(), ::altLetterOf)
}

private fun altLetterOf(binding: KeySequence): Char? {
    val first = binding.shortcuts.first()
    val letter = first.key.singleOrNull()?.takeIf(Char::isLetter)
    return letter?.takeIf { first.modifiers == setOf(KeyModifier.Alt) }
}
