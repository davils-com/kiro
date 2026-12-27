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

package com.davils.kiro.ui.components.primitive.roving

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.isChord

internal fun Modifier.rovingKeys(
    orientation: Orientation,
    isReversed: Boolean,
    isEnabled: () -> List<Boolean>,
    current: () -> Int,
    onTarget: (Int) -> Unit,
): Modifier = onKeyEvent { event ->
    val move = rovingMoveOf(key = event.key, orientation = orientation, isReversed = isReversed)
        ?.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
    val target = move?.let { step ->
        rovingTarget(move = step, current = maxOf(a = current(), b = 0), isEnabled = isEnabled())
    }
    target?.let(onTarget)
    target != null
}
