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
 * What is recorded of the place of the windows of a [WindowKind], so that a snapshot or its [WindowStore] keeps it and
 * a window opens that way again.
 *
 * @since 1.0.0
 */
public enum class WindowMemory {
    /**
     * As [Keep] for the main kind, the first one of
     * [com.davils.kiro.application.addon.navigation.NavigationBuilder.windows], and as [Forget] for every other kind.
     *
     * @since 1.0.0
     */
    Automatic,

    /**
     * The place is recorded and restored.
     *
     * @since 1.0.0
     */
    Keep,

    /**
     * Only the size is recorded and restored, and whether the window was maximized or covered its screen. The window
     * opens where its [WindowOrigin] says, never where it was, and shrinks to the screen unless
     * [WindowKind.isFitted] says otherwise.
     *
     * @since 1.0.0
     */
    Size,

    /**
     * The place is never recorded, and one an older snapshot kept is ignored.
     *
     * @since 1.0.0
     */
    Forget,
}
