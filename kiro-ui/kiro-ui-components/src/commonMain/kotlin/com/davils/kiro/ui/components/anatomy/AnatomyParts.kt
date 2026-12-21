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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned

internal val LocalAnatomy: ProvidableCompositionLocal<AnatomyRegistry?> = staticCompositionLocalOf { null }

/**
 * Marks this element as a part of the [Anatomy] around it, which draws a line from it to the label of the
 * [AnatomyPart] with the same [key].
 *
 * Outside of an anatomy the modifier does nothing, so a component can keep its marks.
 *
 * @param key the key of the part, unique in its anatomy.
 * @param anchor where in the element the line begins, such as its center or the middle of an edge.
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.anatomyPart(key: String, anchor: Alignment = Alignment.Center): Modifier {
    val registry = LocalAnatomy.current ?: return this
    DisposableEffect(key1 = registry, key2 = key) { onDispose { registry.forget(key) } }
    return onGloballyPositioned { coordinates -> registry.part(key = key, coordinates = coordinates, anchor = anchor) }
}
