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

package com.davils.kiro.ui.core.state

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Shows the hand over something that can be pressed.
 *
 * @param enabled whether it can be pressed; the cursor stays as it is otherwise.
 * @return the modifier.
 * @since 1.0.0
 */
@DavilsInternal
public fun Modifier.pressableCursor(enabled: Boolean = true): Modifier {
    if (!enabled) return this
    return pointerHoverIcon(PointerIcon.Hand)
}
