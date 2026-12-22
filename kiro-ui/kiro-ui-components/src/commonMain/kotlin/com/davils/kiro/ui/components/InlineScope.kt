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

package com.davils.kiro.ui.components

import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The scope of the content of a component that shows text and icons in a row, such as a button or a badge.
 *
 * @since 1.0.0
 */
@LayoutScopeMarker
@Immutable
public interface InlineScope : RowScope {
    /**
     * Shows an icon in the row; a [IconPlacement.Leading] or [IconPlacement.Trailing] icon reaches into the padding
     * of the component on its side.
     *
     * @param icon the icon to draw.
     * @param placement where the icon sits in the row.
     * @param contentDescription what the icon says to assistive technology, or `null` for an icon that only decorates
     * a text beside it.
     * @since 1.0.0
     */
    @Composable
    public fun Icon(icon: IconGraphic, placement: IconPlacement, contentDescription: String? = null)
}
