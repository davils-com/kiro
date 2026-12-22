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

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize

internal val SmallestTarget: Dp = 24.dp

@Composable
internal fun Target(drawn: DpSize, enabled: Boolean, onClick: () -> Unit) {
    if (!enabled) return
    val click by rememberUpdatedState(onClick)
    val width = maxOf(a = drawn.width, b = SmallestTarget)
    val height = maxOf(a = drawn.height, b = SmallestTarget)
    val taps = Modifier.pointerInput(drawn) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val isInside = boundsOf(space = size.toSize(), drawn = drawn.toSize()).contains(down.position)
            val up = down.takeUnless { isInside }?.let { first -> releasedAfter(first) }
            if (up != null) click()
        }
    }
    Box(modifier = Modifier.requiredSizeIn(minWidth = width, minHeight = height).then(taps))
}

private suspend fun AwaitPointerEventScope.releasedAfter(down: PointerInputChange): PointerInputChange? {
    down.consume()
    val up = waitForUpOrCancellation()
    up?.consume()
    return up
}

private fun boundsOf(space: Size, drawn: Size): Rect {
    val corner = space.center - drawn.center
    return Rect(offset = corner, size = drawn)
}
