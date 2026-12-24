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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalUriHandler
import com.davils.kiro.ui.markdown.view.ImageSource
import com.davils.kiro.ui.markdown.view.MarkdownActions
import com.davils.kiro.ui.markdown.view.MarkdownState
import com.davils.kiro.ui.markdown.view.MarkdownStyle
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.launch

@Composable
internal fun rememberRendering(
    state: MarkdownState,
    actions: MarkdownActions,
    images: ImageSource,
    style: MarkdownStyle,
): Rendering {
    val system = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(actions)
    val links = actions.links
    val isReadOnly = actions.onTask == null
    return remember(state, style, images, links, isReadOnly) {
        val open: (String) -> Unit = { destination ->
            val opener = current.onLink ?: { address -> isolated { system.openUri(address) }.getOrDefault(Unit) }
            opener(destination)
        }
        val follow: (String) -> (() -> Unit)? = { destination ->
            val anchor = destination.removePrefix("#").takeIf { destination.startsWith('#') }
            val jump = anchor?.let { id -> { val _ = scope.launch { state.jumpTo(id) } } }
            jump ?: { open(destination) }.takeIf { links.allows(destination) }
        }
        val change: TaskChange = { item, isChecked -> current.onTask?.invoke(item, isChecked) }
        Rendering(
            state = state,
            style = style,
            images = images,
            onTask = change.takeUnless { isReadOnly },
            follow = follow,
        )
    }
}
