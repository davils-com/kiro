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

package com.davils.kiro.ui.data.gantt

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester

@Stable
internal class GanttFocus {
    private val requesters: MutableMap<String, FocusRequester> = mutableMapOf()

    private var pending: String? = null

    var focused: String? by mutableStateOf(null)

    var message: String by mutableStateOf("")

    fun requester(id: String): FocusRequester = requesters.getOrPut(id) { FocusRequester() }

    fun canFocus(id: String, stop: String?): Boolean = id == pending ?: stop

    fun settle() {
        pending = null
    }

    fun move(id: String) {
        pending = id
        focused = id
        requesters[id]?.requestFocus()
    }
}
