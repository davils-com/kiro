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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class SortableGrab {
    var key: Any? by mutableStateOf(null)

    var spoken: String by mutableStateOf("")

    var origin: Int = -1

    var previous: Any? = null

    var awaited: Int = -1

    var isDragged: Boolean = false

    fun take(key: Any, origin: Int, previous: Any?) {
        this.key = key
        this.origin = origin
        this.previous = previous
        awaited = -1
    }

    fun clear() {
        key = null
        origin = -1
        previous = null
        awaited = -1
    }
}
