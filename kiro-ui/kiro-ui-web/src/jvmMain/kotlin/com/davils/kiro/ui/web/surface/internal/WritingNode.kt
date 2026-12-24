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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.PlatformTextInputModifierNode
import androidx.compose.ui.platform.establishTextInputSession
import com.davils.kiro.platform.web.view.PaintedView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class WritingNode(private var view: PaintedView, private var isWriting: Boolean) :
    Modifier.Node(),
    PlatformTextInputModifierNode {
    private var session: Job? = null

    override fun onAttach() {
        if (isWriting) start()
    }

    override fun onDetach() {
        session = null
    }

    fun follow(view: PaintedView, isWriting: Boolean) {
        val isSame = this.view == view && this.isWriting == isWriting
        this.view = view
        this.isWriting = isWriting
        if (isSame) return
        session?.cancel()
        if (isWriting) start()
    }

    private fun start() {
        val request = WritingRequest(input = view.input, caret = ::caret)
        session = coroutineScope.launch { establishTextInputSession { startInputMethod(request) } }
    }

    private fun caret(): Rect? {
        val bounds = view.writing.value ?: return null
        val inside = Offset(x = bounds.left.toFloat(), y = bounds.top.toFloat())
        return Rect(
            offset = requireLayoutCoordinates().positionInRoot() + inside,
            size = Size(width = bounds.width.toFloat(), height = bounds.height.toFloat()),
        )
    }
}
