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

package com.davils.kiro.ui.terminal.screen

/**
 * What a [ScreenBadge] says about its line or the command in it.
 *
 * @since 1.0.0
 */
public enum class ScreenBadgeKind {
    /**
     * The command is waited for or runs.
     *
     * @since 1.0.0
     */
    Open,

    /**
     * The command ended well.
     *
     * @since 1.0.0
     */
    Success,

    /**
     * The command failed.
     *
     * @since 1.0.0
     */
    Failure,

    /**
     * The user marked the line to come back to it.
     *
     * @since 1.0.0
     */
    Bookmark,
}
