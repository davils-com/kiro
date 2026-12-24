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

package com.davils.kiro.ui.code.terminal

import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.ui.components.scrollarea.keyScrollOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal fun scrolledBy(event: KeyEvent, state: TerminalState, scope: CoroutineScope, step: Float): Boolean {
    val move = state.list.keyScrollOf(event = event, step = step, toEnd = state::scrollToEnd)
    move?.let { action ->
        scope.launch {
            action()
            state.settle()
        }
    }
    return move != null
}
