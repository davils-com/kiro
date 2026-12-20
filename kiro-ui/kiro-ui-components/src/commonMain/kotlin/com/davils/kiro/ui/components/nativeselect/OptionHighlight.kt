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

package com.davils.kiro.ui.components.nativeselect

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

private val confirmKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter, Key.Spacebar)

@Stable
internal class OptionHighlight<T>(var options: List<NativeSelectEntry.Option<T>>, first: Int) {
    var index: Int by mutableIntStateOf(first)
        private set

    var isPointed: Boolean by mutableStateOf(false)
        private set

    val option: NativeSelectEntry.Option<T>? get() = options.getOrNull(index)

    fun point(index: Int) {
        this.index = index
        isPointed = true
    }

    fun handle(event: KeyEvent, onSelect: (T) -> Unit): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val step = arrowSteps[event.key]
        step?.let(::move)
        val chosen = option.takeIf { event.key in confirmKeys }
        chosen?.let { found -> onSelect(found.value) }
        return step != null || chosen != null
    }

    private fun move(step: Int) {
        isPointed = false
        stepFrom(options = options, index = index, delta = step)?.let { next -> index = next }
    }
}
