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

import com.davils.kiro.application.addon.navigation.stack.NavigationResult

/**
 * How [WindowRouter.close] and [WindowRouter.closeAll] ended.
 *
 * @since 1.0.0
 */
public sealed interface WindowCloseResult {
    /**
     * The windows are closed.
     *
     * @since 1.0.0
     */
    public object Closed : WindowCloseResult {
        /**
         * Names the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Closed"
    }

    /**
     * A leave guard kept an entry, or failed or timed out, so no window was closed.
     *
     * @property navigation the refusal: [NavigationResult.Blocked], [NavigationResult.TimedOut],
     *   [NavigationResult.Failed], or [NavigationResult.Busy] when too many requests wait already.
     * @since 1.0.0
     */
    public class Refused internal constructor(public val navigation: NavigationResult) : WindowCloseResult {
        /**
         * Shows the refusal.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Refused($navigation)"
    }

    /**
     * The window is not open, or is closing already.
     *
     * @since 1.0.0
     */
    public object NotOpen : WindowCloseResult {
        /**
         * Names the result.
         *
         * @return the result as text.
         * @since 1.0.0
         */
        override fun toString(): String = "NotOpen"
    }
}
