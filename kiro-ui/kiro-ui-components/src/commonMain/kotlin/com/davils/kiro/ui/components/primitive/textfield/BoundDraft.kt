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

package com.davils.kiro.ui.components.primitive.textfield

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class BoundDraft<T> {
    var text: String? by mutableStateOf(null)
        private set

    private var seen: List<T> = emptyList()
    private var expected: List<T> = emptyList()

    fun bind(value: T, isEnabled: Boolean) {
        val isForeign = value !in seen && value !in expected
        if (value !in seen) expected = emptyList()
        seen = listOf(value)
        if (isForeign || !isEnabled) text = null
    }

    fun type(text: String) {
        this.text = text
    }

    fun expect(value: T) {
        expected = listOf(value)
    }

    fun drop() {
        text = null
    }

    override fun toString(): String = "BoundDraft(isTyping=${text != null})"
}
