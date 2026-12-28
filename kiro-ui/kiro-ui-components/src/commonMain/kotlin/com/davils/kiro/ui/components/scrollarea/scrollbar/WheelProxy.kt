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

package com.davils.kiro.ui.components.scrollarea.scrollbar

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Returns the modifier that lets the vertical wheel of a mouse scroll [target], which moves sideways. What [target]
 * does not take is left to the containers around it.
 *
 * @param target what the wheel scrolls.
 * @param isEnabled whether the wheel scrolls it.
 * @return the modifier, or an empty one while [isEnabled] is `false`.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun wheelProxy(target: ScrollableState, isEnabled: Boolean): Modifier {
    val latest by rememberUpdatedState(target)
    val proxy = rememberScrollableState { delta -> latest.dispatchRawDelta(delta) }
    if (!isEnabled) return Modifier
    return Modifier.scrollable(state = proxy, orientation = Orientation.Vertical, reverseDirection = true)
}
