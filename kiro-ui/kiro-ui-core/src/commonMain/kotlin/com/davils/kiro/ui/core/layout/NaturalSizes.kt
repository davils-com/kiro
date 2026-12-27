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

package com.davils.kiro.ui.core.layout

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.layout.internal.BoundedSizeElement
import com.davils.kiro.ui.core.layout.internal.NaturalSizeElement
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Makes an element as wide as its content wants to be, however long that content is.
 *
 * It takes the place of `width(IntrinsicSize)` of Compose, which refuses a width that a measurement cannot represent.
 * Here such a content gets the largest width there is. The texts in it need [boundedNaturalSize], which `Text` of
 * `kiro-ui-components` has by itself.
 *
 * @param size whether the content gets the smallest or the largest width it wants.
 * @return the modifier.
 * @since 1.0.0
 */
@DavilsInternal
public fun Modifier.naturalWidth(size: IntrinsicSize = IntrinsicSize.Max): Modifier =
    this then NaturalSizeElement(size = size, isWidth = true)

/**
 * Makes an element as tall as its content wants to be, however tall that content is.
 *
 * It takes the place of `height(IntrinsicSize)` of Compose, as [naturalWidth] does for the width.
 *
 * @param size whether the content gets the smallest or the largest height it wants.
 * @return the modifier.
 * @since 1.0.0
 */
@DavilsInternal
public fun Modifier.naturalHeight(size: IntrinsicSize = IntrinsicSize.Max): Modifier =
    this then NaturalSizeElement(size = size, isWidth = false)

/**
 * Keeps the natural size of a text within what a measurement can represent.
 *
 * It stands directly in front of the text, because Compose already lays the text out while it is asked for its natural
 * size. A text wants at most 32,766 pixels of width then, which leaves room for what stands around it; a longer one
 * wraps there. The measurement itself stays as it is.
 *
 * @return the modifier.
 * @since 1.0.0
 */
@DavilsInternal
public fun Modifier.boundedNaturalSize(): Modifier = this then BoundedSizeElement
