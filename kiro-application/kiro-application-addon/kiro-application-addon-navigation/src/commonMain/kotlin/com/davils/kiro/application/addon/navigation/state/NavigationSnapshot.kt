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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.state

import com.davils.kiro.application.addon.navigation.state.internal.SnapshotFormat
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.outcome.Outcome

/**
 * The windows of the navigation and the links of their stacks, as a [SnapshotStore] keeps them between runs.
 *
 * Its [text] is a strict format of its own in printable ASCII, at most
 * [com.davils.kiro.application.addon.navigation.Limits.MAX_SNAPSHOT_BYTES] bytes, one item per line. Each window
 * may follow its line with its geometry: its mode, then its left and top edge, its width and its height in whole dp.
 *
 * ```
 * kiro-navigation 2
 * focus 0
 * window main
 * geometry floating 120 80 1280 860
 * link /
 * link /servers/3
 * ```
 *
 * A snapshot holds links, which hold values of routes, so its `toString` shows only counts. It holds no entry that a
 * reactive redirect opened.
 *
 * @property focus the index of the focused window in [windows]; `0` without windows.
 * @since 1.0.0
 */
public class NavigationSnapshot internal constructor(windows: List<WindowSnapshot>, public val focus: Int) {
    /**
     * The windows in the order they were opened.
     *
     * @since 1.0.0
     */
    public val windows: List<WindowSnapshot> = windows.immutableList()

    /**
     * The snapshot in its text format.
     *
     * @since 1.0.0
     */
    public val text: String by lazy { SnapshotFormat.write(this) }

    /**
     * Shows the counts of windows and links, never a link.
     *
     * @return the snapshot as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "NavigationSnapshot(windows=${windows.size}, links=${windows.sumOf { window -> window.links.size }})"

    /**
     * Reads snapshots.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The version of the format this release writes. It reads this version and every one before; version `1`
         * has no geometries.
         *
         * @since 1.0.0
         */
        public const val VERSION: Int = 2

        /**
         * Parses [text] strictly; nothing in it is repaired.
         *
         * @param text the text, which may have been changed by anyone with access to the store.
         * @return the snapshot, or why it was refused.
         * @since 1.0.0
         */
        public fun parse(text: String): Outcome<NavigationSnapshot, SnapshotRefusal> = SnapshotFormat.read(text)
    }
}
