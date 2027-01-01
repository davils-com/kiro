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

package com.davils.kiro.ui.terminal.writing.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.PlatformTextInputModifierNode
import androidx.compose.ui.platform.establishTextInputSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class WritingNode(private var writing: Writing) :
    Modifier.Node(),
    PlatformTextInputModifierNode {
    private var session: Job? = null

    override fun onAttach() {
        if (writing.isActive) start()
    }

    override fun onDetach() {
        session = null
        writing.state.draft = ""
    }

    fun follow(next: Writing) {
        val isSame = writing.state == next.state && writing.isActive == next.isActive
        writing = next
        if (isSame) return
        session?.cancel()
        writing.state.draft = ""
        if (writing.isActive) start()
    }

    private fun start() {
        val request = WritingRequest(
            terminal = writing.state,
            onText = { text -> writing.onText(text) },
            caret = ::caret,
        )
        session = coroutineScope.launch { establishTextInputSession { startInputMethod(request) } }
    }

    private fun caret(): Rect? {
        val place = writing.caret()
        return place?.takeIf { isAttached }?.translate(requireLayoutCoordinates().positionInRoot())
    }
}
