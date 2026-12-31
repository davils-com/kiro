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

package com.davils.kiro.application.addon.navigation

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The hard limits of the navigation, checked before any work that grows with them.
 *
 * A request beyond a limit is refused, never truncated: a description with a violation, a link with a
 * [com.davils.kiro.application.addon.navigation.route.LinkRefusal] and a navigation with a result that names why.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest id of a destination, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_ID_LENGTH: Int = 128

    /**
     * The longest name of an application on the desktop, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_APPLICATION_NAME_LENGTH: Int = 128

    /**
     * The longest name of a parameter, of a result key and of a denial code, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_NAME_LENGTH: Int = 64

    /**
     * The most entries one back stack holds.
     *
     * @since 1.0.0
     */
    public const val MAX_STACK_DEPTH: Int = 64

    /**
     * The most destinations the forward history of one back stack remembers; the farthest are forgotten first.
     *
     * @since 1.0.0
     */
    public const val MAX_FORWARD: Int = 64

    /**
     * The most redirects one request follows before it is denied.
     *
     * @since 1.0.0
     */
    public const val MAX_REDIRECTS: Int = 4

    /**
     * The most requests that wait behind the running one of a page router; one more is answered with `Busy`.
     *
     * @since 1.0.0
     */
    public const val MAX_PENDING: Int = 16

    /**
     * The most windows open at a time.
     *
     * @since 1.0.0
     */
    public const val MAX_WINDOWS: Int = 32

    /**
     * The most openings of windows that wait behind another one of the same kind; one more is refused at once with
     * `Busy`.
     *
     * @since 1.0.0
     */
    public const val MAX_WAITING_OPENINGS: Int = 32

    /**
     * The most destinations one navigation knows.
     *
     * @since 1.0.0
     */
    public const val MAX_DESTINATIONS: Int = 1_024

    /**
     * The most entries of one menu.
     *
     * @since 1.0.0
     */
    public const val MAX_MENU_ENTRIES: Int = 512

    /**
     * The most elements a menu shows of a list it follows, unless its description names another number.
     *
     * @since 1.0.0
     */
    public const val MAX_LIVE_ENTRIES: Int = 64

    /**
     * The deepest nesting of the groups of one menu.
     *
     * @since 1.0.0
     */
    public const val MAX_MENU_DEPTH: Int = 8

    /**
     * The longest link and the longest path template, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_PATH_LENGTH: Int = 2_048

    /**
     * The most segments of a path.
     *
     * @since 1.0.0
     */
    public const val MAX_PATH_SEGMENTS: Int = 32

    /**
     * The longest value of a parameter after it was decoded, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_PARAMETER_LENGTH: Int = 512

    /**
     * The most query parameters of one link, and the most parameters one destination declares.
     *
     * @since 1.0.0
     */
    public const val MAX_QUERY_PARAMETERS: Int = 32

    /**
     * The largest snapshot of the navigation, in bytes.
     *
     * @since 1.0.0
     */
    public const val MAX_SNAPSHOT_BYTES: Int = 64 * 1_024

    /**
     * The most kinds of windows whose place is kept; beyond them the one that was recorded longest ago is forgotten.
     *
     * @since 1.0.0
     */
    public const val MAX_PLACES: Int = 64

    /**
     * The most tabs a workspace holds, those in windows of their own included. Opening one more is denied with
     * [com.davils.kiro.application.addon.navigation.guard.Denial.WORKSPACE_FULL].
     *
     * @since 1.0.0
     */
    public const val MAX_VIEWS: Int = 64

    /**
     * The most characters the text of a workspace has.
     *
     * @since 1.0.0
     */
    public const val MAX_WORKSPACE_LENGTH: Int = 512 * 1_024

    /**
     * The largest distance of a window from the origin of the screens, and its largest width and height, in dp.
     *
     * @since 1.0.0
     */
    public const val MAX_WINDOW_EXTENT: Int = 100_000

    /**
     * The most roles one destination requires.
     *
     * @since 1.0.0
     */
    public const val MAX_ROLES: Int = 32

    /**
     * The longest role, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_ROLE_LENGTH: Int = 256

    /**
     * The most route guards of one destination, and the most leave guards of one entry.
     *
     * @since 1.0.0
     */
    public const val MAX_GUARDS: Int = 16

    /**
     * The most sections of one destination.
     *
     * @since 1.0.0
     */
    public const val MAX_SECTIONS: Int = 16

    /**
     * The most results one entry holds, and the most callers that wait for the results of one entry.
     *
     * @since 1.0.0
     */
    public const val MAX_RESULTS: Int = 16

    /**
     * The most close handlers of one entry.
     *
     * @since 1.0.0
     */
    public const val MAX_CLOSE_HANDLERS: Int = 16

    /**
     * The longest title of an entry, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_TITLE_LENGTH: Int = 256

    /**
     * The most reactive redirects declared in one place: the navigation, one window kind or one destination.
     *
     * @since 1.0.0
     */
    public const val MAX_CONDITIONS: Int = 16

    /**
     * The longest timeout of the navigation.
     *
     * @since 1.0.0
     */
    public val MAX_TIMEOUT: Duration = 10.minutes
}
