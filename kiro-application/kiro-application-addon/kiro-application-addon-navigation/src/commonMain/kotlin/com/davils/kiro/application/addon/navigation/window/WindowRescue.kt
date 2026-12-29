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

package com.davils.kiro.application.addon.navigation.window

/**
 * Where a window of a [WindowKind] opens when the place that was kept for it is out of reach, because its screen is
 * gone or shows only a sliver of it, such as after a change of the resolution.
 *
 * @since 1.0.0
 */
public enum class WindowRescue {
    /**
     * In the middle of the primary screen, in the size it had.
     *
     * @since 1.0.0
     */
    Center,

    /**
     * On the screen nearest to its place, in the size it had, moved only as far as it takes to show the whole window.
     *
     * @since 1.0.0
     */
    Nearest,

    /**
     * As if no place was kept: where the [WindowKind.origin] says, in the size its renderer names.
     *
     * @since 1.0.0
     */
    Origin,
}
