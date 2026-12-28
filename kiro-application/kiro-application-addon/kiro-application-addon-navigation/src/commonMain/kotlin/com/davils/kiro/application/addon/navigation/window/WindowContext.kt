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

import kotlinx.coroutines.CoroutineScope

/**
 * What the controller of a window gets: its window and a scope that ends with it.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface WindowContext {
    /**
     * The window. It has no entry yet while its controller is created.
     *
     * @since 1.0.0
     */
    public val window: WindowHandle

    /**
     * A scope that is cancelled when the window is closed, after its entries. Its failures reach the failure handler of
     * the application, never the router.
     *
     * @since 1.0.0
     */
    public val scope: CoroutineScope
}
