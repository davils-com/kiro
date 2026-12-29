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

import com.davils.kiro.application.addon.navigation.route.Route

/**
 * What the controller of a window gets: its window and the routes it opens with.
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
     * The routes the window opens with, from the start of its kind to the page on top; more than two only for a window
     * a snapshot restores. A kind whose start has parameters reads from the first one what the window is for, such as
     * the project it shows, before any page exists.
     *
     * A route guard may still lead somewhere else, and the pages change afterwards; [WindowHandle.pages] tells what
     * is shown.
     *
     * @since 1.0.0
     */
    public val routes: List<Route>
}
