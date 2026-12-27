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

package com.davils.kiro.ui.components.questionnaire

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput

internal fun Modifier.countingOnce(step: () -> Int): Modifier = pointerInput(Unit) {
    var place = Offset.Zero
    var time = -viewConfiguration.doubleTapTimeoutMillis
    var before = step()
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val press = event.changes.first().takeIf { event.type == PointerEventType.Press } ?: continue
            val isSoon = press.uptimeMillis - time < viewConfiguration.doubleTapTimeoutMillis
            val isNear = (press.position - place).getDistance() <= viewConfiguration.touchSlop
            if (isSoon && isNear && step() != before) event.changes.forEach(PointerInputChange::consume)
            place = press.position
            time = press.uptimeMillis
            before = step()
        }
    }
}
