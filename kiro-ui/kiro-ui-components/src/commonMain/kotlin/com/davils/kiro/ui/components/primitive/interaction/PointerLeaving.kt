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

import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Returns whether the pointer is gone after this event: a mouse that left the element or the last finger that was
 * lifted, which never says that it leaves.
 *
 * @return whether the pointer is gone.
 * @since 1.0.0
 */
@DavilsInternal
public fun PointerEvent.isLeaving(): Boolean {
    val isLifted = changes.all { change -> change.type == PointerType.Touch && !change.pressed }
    return type == PointerEventType.Exit || isLifted
}
