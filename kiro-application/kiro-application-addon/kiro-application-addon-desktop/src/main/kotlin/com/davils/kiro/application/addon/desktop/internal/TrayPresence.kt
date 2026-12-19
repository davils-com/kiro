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

internal class TrayPresence(isDescribed: Boolean) {
    private val shown: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val visibility: StateFlow<Boolean> = shown.asStateFlow()

    val bubbles: TrayBubbles = TrayBubbles(isDescribed = isDescribed)

    fun appeared() {
        shown.value = true
    }

    fun disappeared() {
        shown.value = false
    }

    fun withheld() {
        bubbles.withhold()
        disappeared()
    }
}
