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

package com.davils.kiro.ui.ai.picker

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class PickerState {
    var query: String by mutableStateOf("")
        private set

    var highlighted: Int by mutableStateOf(0)
        private set

    var isPointed: Boolean by mutableStateOf(false)
        private set

    var isMoved: Boolean by mutableStateOf(false)
        private set

    fun type(text: String) {
        query = text
        highlighted = 0
        isPointed = false
        isMoved = false
    }

    fun move(delta: Int, size: Int) {
        if (size == 0) return
        highlighted = (highlighted + delta).mod(size)
        isPointed = false
        isMoved = true
    }

    fun point(index: Int) {
        highlighted = index
        isPointed = true
        isMoved = false
    }

    fun reset() {
        type(text = "")
    }

    override fun toString(): String = "PickerState(highlighted=$highlighted, isPointed=$isPointed, isMoved=$isMoved)"
}
