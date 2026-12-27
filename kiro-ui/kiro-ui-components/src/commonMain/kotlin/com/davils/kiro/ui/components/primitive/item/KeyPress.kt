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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.ui.input.key.Key

internal class KeyPress {
    private var key: Key? = null
    private var target: ItemKey? = null
    private var isReachable: Boolean = false

    fun press(key: Key, target: ItemKey?): Boolean {
        val isNew = this.key != key
        if (isNew) {
            this.key = key
            this.target = target
        }
        return isNew
    }

    fun release(key: Key): ItemKey? {
        val released = target.takeIf { this.key == key }
        if (this.key == key) clear()
        return released
    }

    fun follow(isFocused: Boolean) {
        if (isReachable && !isFocused) clear()
        isReachable = isFocused
    }

    fun clear() {
        key = null
        target = null
    }
}
