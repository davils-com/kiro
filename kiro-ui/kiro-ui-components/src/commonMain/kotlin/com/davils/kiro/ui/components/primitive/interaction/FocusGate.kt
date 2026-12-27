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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

@Stable
internal class FocusGate {
    private val requester: FocusRequester = FocusRequester()
    private var isOpen: Boolean by mutableStateOf(false)

    fun item(isTabbable: Boolean): Modifier = Modifier
        .focusRequester(requester)
        .onFocusChanged { focus -> if (!focus.hasFocus) isOpen = false }
        .focusProperties { canFocus = isTabbable || isOpen }

    fun first(action: () -> Unit): () -> Unit = {
        enter()
        action()
    }

    private fun enter() {
        isOpen = true
        isOpen = requester.requestFocus()
    }

    override fun toString(): String = "FocusGate(isOpen=$isOpen)"
}

@Composable
internal fun rememberFocusGate(): FocusGate = remember { FocusGate() }
