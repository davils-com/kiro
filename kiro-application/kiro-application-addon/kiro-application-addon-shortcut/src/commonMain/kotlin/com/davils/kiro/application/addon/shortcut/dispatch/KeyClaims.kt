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

package com.davils.kiro.application.addon.shortcut.dispatch

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke

/**
 * The [KeyClaims] of the [ShortcutHost] around the content, or null outside of one.
 *
 * @since 1.0.0
 */
public val LocalKeyClaims: ProvidableCompositionLocal<KeyClaims?> = staticCompositionLocalOf { null }

/**
 * The bindings of a window that the operating system carries out itself, such as those of the menu bar of macOS, and
 * that a [ShortcutHost] therefore leaves alone, so that no action starts twice. Use it on the thread of the user
 * interface.
 *
 * @since 1.0.0
 */
public class KeyClaims {
    private val claims: MutableMap<Any, Set<KeySequence>> = mutableMapOf()
    private val covers: SnapshotStateList<Any> = mutableStateListOf()

    /**
     * Whether a dialog, a sheet or a question lies over the window, so that whoever carries out bindings outside of the
     * [ShortcutHost] starts only the actions with `isAvailableInDialogs`. Read it in a composition to follow it.
     *
     * @since 1.0.0
     */
    public val isCovered: Boolean get() = covers.isNotEmpty()

    /**
     * Tells that [owner] lies over the window. A [ShortcutLayer] does it by itself.
     *
     * @param owner what lies over the window, by its identity.
     * @since 1.0.0
     */
    public fun cover(owner: Any) {
        uncover(owner)
        covers += owner
    }

    /**
     * Tells that [owner] no longer lies over the window.
     *
     * @param owner what lay over the window.
     * @since 1.0.0
     */
    public fun uncover(owner: Any) {
        val _ = covers.removeAll { cover -> cover === owner }
    }

    /**
     * Claims [bindings] for [owner] in place of what it claimed before.
     *
     * @param owner who carries them out, by its identity.
     * @param bindings the bindings.
     * @since 1.0.0
     */
    public fun claim(owner: Any, bindings: Set<KeySequence>) {
        claims[owner] = bindings.toSet()
    }

    /**
     * Gives back what [owner] claimed.
     *
     * @param owner who carried them out.
     * @since 1.0.0
     */
    public fun release(owner: Any) {
        val _ = claims.remove(owner)
    }

    override fun toString(): String = "KeyClaims(owners=${claims.size})"

    internal fun contains(strokes: List<Stroke>, platform: KeyPlatform): Boolean =
        claims.values.any { bindings -> bindings.any { binding -> Stroke.of(binding, platform) == strokes } }
}
