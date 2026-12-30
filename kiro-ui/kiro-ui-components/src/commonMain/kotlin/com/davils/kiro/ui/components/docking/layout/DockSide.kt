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

package com.davils.kiro.ui.components.docking.layout

import com.davils.kiro.ui.components.Orientation

/**
 * A side of a group or of a whole area at which a view is put to split it.
 *
 * @property orientation how the parts of the split lie to each other.
 * @property isBefore whether the view comes before what is there.
 * @since 1.0.0
 */
public enum class DockSide(public val orientation: Orientation, public val isBefore: Boolean) {
    /**
     * The side at which a line begins, the left one where people read from left to right.
     *
     * @since 1.0.0
     */
    Start(orientation = Orientation.Horizontal, isBefore = true),

    /**
     * The upper side.
     *
     * @since 1.0.0
     */
    Top(orientation = Orientation.Vertical, isBefore = true),

    /**
     * The side at which a line ends, the right one where people read from left to right.
     *
     * @since 1.0.0
     */
    End(orientation = Orientation.Horizontal, isBefore = false),

    /**
     * The lower side.
     *
     * @since 1.0.0
     */
    Bottom(orientation = Orientation.Vertical, isBefore = false),
}
