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

package com.davils.kiro.application.addon.desktop.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class TrayPresence(val bubbles: TrayBubbles) {
    private val shown: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val visibility: StateFlow<Boolean> = shown.asStateFlow()

    fun follow(isShown: Boolean) {
        shown.value = isShown
        bubbles.follow(isShown)
    }

    fun disappeared() {
        shown.value = false
    }

    override fun toString(): String = "TrayPresence(isShown=${shown.value})"
}
