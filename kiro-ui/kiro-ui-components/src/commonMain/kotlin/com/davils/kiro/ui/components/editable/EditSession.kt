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

package com.davils.kiro.ui.components.editable

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class EditSession {
    var isEditing: Boolean by mutableStateOf(false)
        private set

    var isReturning: Boolean by mutableStateOf(false)
        private set

    var draft: String by mutableStateOf("")

    fun begin(value: String) {
        draft = value
        isReturning = false
        isEditing = true
    }

    fun finish(current: String, isKept: Boolean, isReturning: Boolean): String? {
        if (!isEditing) return null
        isEditing = false
        this.isReturning = isReturning
        return draft.takeIf { typed -> isKept && typed != current }
    }

    fun returned() {
        isReturning = false
    }

    override fun toString(): String = "EditSession(isEditing=$isEditing)"
}
