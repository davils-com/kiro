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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.LayoutScopeMarker
import androidx.compose.runtime.Immutable

/**
 * The scope of the parts of a [DropZone]: the column they are placed in, together with what the area shows.
 *
 * @since 1.0.0
 */
@LayoutScopeMarker
@Immutable
public interface DropZoneScope : ColumnScope {
    /**
     * What the area shows now.
     *
     * @since 1.0.0
     */
    public val status: DropZoneStatus

    /**
     * The colors of the area in this state, while they change between two states.
     *
     * @since 1.0.0
     */
    public val colors: DropZoneColors

    /**
     * Whether the area opens a choice when it is clicked.
     *
     * @since 1.0.0
     */
    public val isBrowsable: Boolean

    /**
     * The style of the area.
     *
     * @since 1.0.0
     */
    public val style: DropZoneStyle
}
