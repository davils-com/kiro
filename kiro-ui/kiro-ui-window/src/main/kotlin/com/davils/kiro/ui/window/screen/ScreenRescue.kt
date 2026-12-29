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

package com.davils.kiro.ui.window.screen

/**
 * Where a remembered window opens when its place is out of reach, because its screen is gone or shows only a sliver of
 * it, such as after a change of the resolution.
 *
 * @since 1.0.0
 */
public enum class ScreenRescue {
    /**
     * In the middle of the primary screen.
     *
     * @since 1.0.0
     */
    Center,

    /**
     * On the screen nearest to its place, moved only as far as it takes to show the whole window.
     *
     * @since 1.0.0
     */
    Nearest,
}
