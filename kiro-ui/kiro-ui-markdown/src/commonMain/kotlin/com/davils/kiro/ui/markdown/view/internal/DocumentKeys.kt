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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.ui.components.scrollarea.keyScrollOf
import com.davils.kiro.ui.components.scrollarea.scrollAreaStyle
import com.davils.kiro.ui.components.scrollarea.scrollKeys
import kotlinx.coroutines.launch

private val pages: Set<Key> = setOf(Key.PageUp, Key.PageDown)

@Composable
internal fun Modifier.documentKeys(state: LazyListState): Modifier {
    val scope = rememberCoroutineScope()
    val turned = onPreviewKeyEvent { event ->
        val turn = state.keyScrollOf(event = event, step = 0f).takeIf { event.key in pages }
        turn?.let { action -> scope.launch { action() } }
        turn != null
    }
    return turned.scrollKeys(state = state, step = scrollAreaStyle().keyStep)
}
