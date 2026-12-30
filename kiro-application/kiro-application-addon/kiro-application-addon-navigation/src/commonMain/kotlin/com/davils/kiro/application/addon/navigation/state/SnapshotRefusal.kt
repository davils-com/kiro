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

package com.davils.kiro.application.addon.navigation.state

/**
 * Why the text of a [NavigationSnapshot] was refused.
 *
 * @since 1.0.0
 */
public enum class SnapshotRefusal {
    /**
     * The text is longer than [com.davils.kiro.application.addon.navigation.Limits.MAX_SNAPSHOT_BYTES] bytes.
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * The text starts as a snapshot of a version this release cannot read.
     *
     * @since 1.0.0
     */
    UnsupportedVersion,

    /**
     * The text breaks the format: a character beyond printable ASCII, an empty or unknown line, a line out of order,
     * a window without a link, a geometry in a text of version `1`, a place in one before version `3`, or two places of
     * one kind.
     *
     * @since 1.0.0
     */
    Malformed,

    /**
     * The snapshot holds more than [com.davils.kiro.application.addon.navigation.Limits.MAX_WINDOWS] windows.
     *
     * @since 1.0.0
     */
    TooManyWindows,

    /**
     * The snapshot holds more than [com.davils.kiro.application.addon.navigation.Limits.MAX_PLACES] places.
     *
     * @since 1.0.0
     */
    TooManyPlaces,

    /**
     * A window holds more than [com.davils.kiro.application.addon.navigation.Limits.MAX_STACK_DEPTH] links.
     *
     * @since 1.0.0
     */
    TooManyLinks,

    /**
     * The kind of a window or of a place is no dotted name in lower case.
     *
     * @since 1.0.0
     */
    InvalidKind,

    /**
     * A link is refused by [com.davils.kiro.application.addon.navigation.route.RouteLink.parse] or is not written in
     * its canonical form.
     *
     * @since 1.0.0
     */
    InvalidLink,

    /**
     * The geometry of a window or of a place names no
     * [com.davils.kiro.application.addon.navigation.window.WindowMode], or one of its numbers is not
     * written in its canonical form or lies beyond
     * [com.davils.kiro.application.addon.navigation.Limits.MAX_WINDOW_EXTENT].
     *
     * @since 1.0.0
     */
    InvalidGeometry,

    /**
     * A workspace holds more views than [com.davils.kiro.application.addon.navigation.Limits.MAX_VIEWS].
     *
     * @since 1.0.0
     */
    TooManyViews,

    /**
     * The focused window is no window of the snapshot.
     *
     * @since 1.0.0
     */
    InvalidFocus,
}
