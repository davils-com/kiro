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

package com.davils.kiro.ui.core.focus

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.core.focus.internal.FocusMark
import com.davils.kiro.ui.core.focus.internal.FocusScopeNode
import com.davils.kiro.ui.core.focus.internal.TextInputNode

/**
 * Remembers which element of a [focusScope] held the focus last, so that the focus returns to it, also after the
 * content left the composition and came back, such as a page after a back. Create it with [rememberFocusScopeState].
 *
 * Only the position of an element is kept, never what it shows. Use it on the thread of the user interface.
 *
 * @since 1.0.0
 */
@Stable
public class FocusScopeState internal constructor(internal var mark: FocusMark?) {
    internal var node: FocusScopeNode? = null

    internal var input: TextInputNode? by mutableStateOf(null)

    /**
     * Whether the scope or an element in it holds the focus.
     *
     * @since 1.0.0
     */
    public var hasFocus: Boolean by mutableStateOf(false)
        internal set

    /**
     * Whether an element in the scope holds the focus, and not the scope itself, which takes it while no element does.
     *
     * @since 1.0.0
     */
    public var isElementFocused: Boolean by mutableStateOf(false)
        internal set

    /**
     * Creates the state of a scope that never held the focus.
     *
     * @since 1.0.0
     */
    public constructor() : this(mark = null)

    /**
     * Moves the focus into the scope: to the element that held it last, else to the element with [initialFocus], else
     * to the scope itself, from where the Tab key leads to its first element.
     *
     * @return whether the scope is shown and took the focus.
     * @since 1.0.0
     */
    public fun requestFocus(): Boolean = node?.enter() ?: false

    /**
     * Gives the focus away, such as when Escape leaves a scope in a layer of its own. Without a call the scope keeps
     * the focus when the element that held it goes away.
     *
     * @since 1.0.0
     */
    public fun release() {
        node?.release()
    }

    /**
     * Returns whether [edit] does something in the text field that held the focus last, such as while a menu has it
     * now. Read it in a composition to follow it. It is `false` once another element of the scope takes the focus.
     *
     * What the field refuses counts as impossible: copying from a field that hides its text, copying without a
     * selection, and every change of a field that is only read.
     *
     * @param edit what to do.
     * @return whether [edit] works now.
     * @since 1.0.0
     */
    public fun canEdit(edit: TextEdit): Boolean = input?.can(edit) == true

    /**
     * Moves the focus back to the text field that held it last and does [edit] there, with the text that was selected
     * in it, as the keys of the field do.
     *
     * @param edit what to do.
     * @return whether the field did it.
     * @since 1.0.0
     */
    public fun edit(edit: TextEdit): Boolean {
        val field = input?.takeIf { found -> found.can(edit) } ?: return false
        return field.perform(edit = edit, enter = ::requestFocus)
    }

    /**
     * Forgets the element that held the focus last, so that the next [requestFocus] starts at the beginning.
     *
     * @since 1.0.0
     */
    public fun forget() {
        mark = null
        input = null
    }

    override fun toString(): String = "FocusScopeState(hasFocus=$hasFocus, isRemembered=${mark != null})"

    internal companion object {
        val SAVER: Saver<FocusScopeState, Any> = Saver(
            save = { state -> state.mark?.run { arrayListOf(key, index, count) } },
            restore = { saved -> FocusScopeState(mark = FocusMark.of(saved)) },
        )
    }
}
