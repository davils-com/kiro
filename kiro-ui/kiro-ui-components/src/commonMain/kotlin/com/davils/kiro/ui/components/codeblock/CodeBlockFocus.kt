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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Shows the focus of a part at the edge of its code block, as a [CodeBlockContent] does: the border takes the focus
 * color and the focus ring appears around the block, so that nothing lies over the code.
 *
 * @param source the interactions of the part.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun CodeBlockScope.CodeBlockFocus(source: InteractionSource) {
    val slots = this as CodeBlockSlots
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    LaunchedEffect(slots, isFocusVisible) { slots.isFocusVisible = isFocusVisible }
}
