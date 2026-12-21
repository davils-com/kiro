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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.ui.Modifier

/**
 * The scope of the content of a [MotionHighlight], which marks the items the highlight moves between.
 *
 * @since 1.0.0
 */
public interface MotionHighlightScope {
    /**
     * Marks this element as the item at [index], so that the highlight moves behind it while the pointer is over it,
     * while the focus is inside it and while it is the selected item.
     *
     * @param index the index of the item, the one the selected index of the highlight names.
     * @return the modifier.
     * @since 1.0.0
     */
    public fun Modifier.highlightItem(index: Int): Modifier
}
