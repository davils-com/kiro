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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.DisposableHandle

/**
 * What the controller of an entry gets: its route, its entry and its router.
 *
 * Thread-safe. Every registration fails once the entry is closed.
 *
 * @param R the class of the route.
 * @since 1.0.0
 */
public interface EntryContext<out R : Route> {
    /**
     * The route of the entry.
     *
     * @since 1.0.0
     */
    public val route: R

    /**
     * The entry.
     *
     * @since 1.0.0
     */
    public val entry: Entry

    /**
     * The router that holds the entry.
     *
     * @since 1.0.0
     */
    public val pages: PageRouter

    /**
     * The window that shows the entry, the window of its section included; `null` only for a page router that runs
     * outside a window router.
     *
     * @since 1.0.0
     */
    public val window: WindowHandle?

    /**
     * Sets the title of the entry.
     *
     * @param text the title, of at most [com.davils.kiro.application.addon.navigation.Limits.MAX_TITLE_LENGTH]
     *   characters.
     * @throws IllegalArgumentException if [text] is longer.
     * @since 1.0.0
     */
    public fun title(text: String)

    /**
     * Sets the translated title of the entry, which follows the language of the application.
     *
     * @param message the title.
     * @since 1.0.0
     */
    public fun title(message: Message)

    /**
     * Registers [guard], which is asked before the entry is closed, unless it is closed by force.
     *
     * @param guard the guard.
     * @return a handle that removes the guard again.
     * @throws IllegalStateException if the entry is closed or holds
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_GUARDS] guards already.
     * @since 1.0.0
     */
    public fun leaveGuard(guard: LeaveGuard): DisposableHandle

    /**
     * Registers [guard] like the other overload and, while [isAskedWhenCovered], also asks it with [LeaveReason.Cover]
     * before a navigation shows another page over the entry, such as for a form whose draft must not be left behind.
     * A dialog or a sheet covers no page.
     *
     * @param guard the guard.
     * @param isAskedWhenCovered whether the guard is also asked before another page covers the entry.
     * @return a handle that removes the guard again.
     * @throws IllegalStateException if the entry is closed or holds
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_GUARDS] guards already.
     * @since 1.0.0
     */
    public fun leaveGuard(guard: LeaveGuard, isAskedWhenCovered: Boolean): DisposableHandle

    /**
     * Sets the result for [key], replacing an earlier one; delivered when the entry is closed to the one that opened
     * it with [PageRouter.navigateForResult] and the same key.
     *
     * @param T the type of the result.
     * @param key the key.
     * @param value the result.
     * @throws IllegalStateException if the entry is closed or holds results for
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_RESULTS] keys already.
     * @since 1.0.0
     */
    public fun <T : Any> setResult(key: ResultKey<T>, value: T)

    /**
     * Registers [handler], which runs once when the entry is closed, contained under `Timeouts.close`; the
     * handlers run in the reverse order of their registration.
     *
     * The router waits for them before it does anything else. A navigation the handler starts in the window of the
     * entry is therefore answered with [NavigationResult.Busy] at once; start it in a scope of your own to have it
     * wait.
     *
     * @param handler the handler, which gets the reason of the close.
     * @throws IllegalStateException if the entry is closed or holds
     *   [com.davils.kiro.application.addon.navigation.Limits.MAX_CLOSE_HANDLERS] handlers already.
     * @since 1.0.0
     */
    public fun onClose(handler: suspend (reason: LeaveReason) -> Unit)
}
