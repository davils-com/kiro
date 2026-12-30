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

/**
 * An edge of a dock area with a stripe, whose panels open beside the tabs.
 *
 * @since 1.0.0
 */
public enum class DockEdge {
    /**
     * The edge at which a line begins, the left one where people read from left to right.
     *
     * @since 1.0.0
     */
    Start,

    /**
     * The edge at which a line ends, the right one where people read from left to right.
     *
     * @since 1.0.0
     */
    End,

    /**
     * The lower edge.
     *
     * @since 1.0.0
     */
    Bottom,
}
