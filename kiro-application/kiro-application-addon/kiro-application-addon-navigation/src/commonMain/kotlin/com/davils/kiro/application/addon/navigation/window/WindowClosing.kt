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
 * Which other windows close together with a window of a [WindowKind]. All of them are asked before the first one
 * closes, and when one has to stay open, every one does.
 *
 * @since 1.0.0
 */
public enum class WindowClosing {
    /**
     * The window closes alone.
     *
     * @since 1.0.0
     */
    Alone,

    /**
     * The windows that were opened from the window close with it, and those that were opened from them.
     *
     * @since 1.0.0
     */
    Children,

    /**
     * Every open window closes with it, such as for the main window of an application that never runs without it.
     *
     * @since 1.0.0
     */
    All,
}
