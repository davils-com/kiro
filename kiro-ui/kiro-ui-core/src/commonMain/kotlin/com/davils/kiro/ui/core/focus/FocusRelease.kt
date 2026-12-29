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

package com.davils.kiro.ui.core.focus

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.focus.internal.FocusReleaseElement

/**
 * Takes the focus from the element that has it when the content is pressed beside every element, such as the empty
 * space next to a field, so that a field takes over what was typed as it does when the user moves on with the Tab key.
 *
 * A press that an element handles, such as a button or a field, is left to that element. With [isEveryPressTaken] the
 * focus goes with every press in the content, as soon as it begins, which fits a title bar whose buttons never take the
 * focus themselves.
 *
 * @param isEnabled whether a press releases the focus.
 * @param isEveryPressTaken whether a press that an element handles releases the focus as well.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.releaseFocusOnPress(isEnabled: Boolean = true, isEveryPressTaken: Boolean = false): Modifier {
    if (!isEnabled) return this
    return this.then(FocusReleaseElement(isEveryPressTaken))
}
