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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.LocalFocusManager

internal class FocusReleaseNode(var isEveryPressTaken: Boolean) :
    DelegatingNode(),
    CompositionLocalConsumerModifierNode {
    init {
        val _ = delegate(
            SuspendingPointerInputModifierNode { awaitEachGesture { if (isReleasing()) release() } },
        )
    }

    private suspend fun AwaitPointerEventScope.isReleasing(): Boolean {
        if (isEveryPressTaken) {
            val _ = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            return true
        }
        val _ = awaitFirstDown(pass = PointerEventPass.Final)
        return waitForUpOrCancellation(PointerEventPass.Final) != null
    }

    private fun release() {
        currentValueOf(LocalFocusManager).clearFocus()
    }
}
