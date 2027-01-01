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

package com.davils.kiro.application.addon.shortcut.action

import com.davils.kiro.translation.core.message.Message

/**
 * Where actions apply: only while the focus of the keyboard is inside a `ShortcutScope` of this context, such as an
 * editor or a list. A top-level value made with [shortcutContext].
 *
 * Two contexts are equal when their ids are.
 *
 * @property id the id, a dotted name in lower case.
 * @property title the title the overview shows, which follows the language of the application.
 * @property isLeading whether the shortcuts of the context come before the focused element. It is for an element that
 *   uses every key itself, such as a terminal. A text field inside would lose the keys of these shortcuts, so it
 *   belongs beside the scope.
 * @since 1.0.0
 */
public class ShortcutContext internal constructor(
    public val id: String,
    public val title: Message,
    public val isLeading: Boolean,
) {
    /**
     * Compares the ids.
     *
     * @param other the other value.
     * @return whether [other] is a context with the same id.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShortcutContext && other.id == id

    /**
     * Hashes the id.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = id.hashCode()

    /**
     * Shows the id.
     *
     * @return the context as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutContext($id)"
}
