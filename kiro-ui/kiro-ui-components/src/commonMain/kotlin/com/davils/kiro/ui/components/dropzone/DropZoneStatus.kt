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

/**
 * What a [DropZone] shows.
 *
 * @since 1.0.0
 */
public enum class DropZoneStatus {
    /**
     * Nothing the area takes is dragged.
     *
     * @since 1.0.0
     */
    Idle,

    /**
     * A content the area takes is dragged over the window.
     *
     * @since 1.0.0
     */
    Active,

    /**
     * That content is over the area and lands there when it is released.
     *
     * @since 1.0.0
     */
    Over,

    /**
     * A content was dropped or pasted just now and not taken.
     *
     * @since 1.0.0
     */
    Refused,

    /**
     * The area takes nothing.
     *
     * @since 1.0.0
     */
    Disabled,
}
