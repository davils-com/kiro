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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.ui.components.primitive.motion.sizeTransition
import com.davils.kiro.ui.components.theme

/**
 * What a [TableOfContentsState] needs from the page it belongs to: how far the page is scrolled, and a way to scroll
 * it.
 *
 * [rememberTableOfContentsScroll] gives one for a scroll state; implement it yourself for another kind of page, or
 * for a test.
 *
 * @since 1.0.0
 */
public interface TableOfContentsScroll {
    /**
     * How far the page is scrolled, in pixels from its start; read from a snapshot state, so that the table of
     * contents follows it.
     *
     * @since 1.0.0
     */
    public val offset: Float

    /**
     * Scrolls the page.
     *
     * @param offset how far the page shall be scrolled, in pixels from its start; a page that cannot scroll that far
     * scrolls as far as it can.
     * @since 1.0.0
     */
    public suspend fun scrollTo(offset: Float)
}

/**
 * Returns the [TableOfContentsScroll] of a page that is scrolled by a [ScrollState].
 *
 * @param state the scroll state of the page.
 * @param animation the animation of a jump to a section, by default the size transition of the theme, which does not
 * move while the motion is reduced.
 * @return the scroll, remembered for [state] and [animation].
 * @since 1.0.0
 */
@Composable
public fun rememberTableOfContentsScroll(
    state: ScrollState,
    animation: AnimationSpec<Float> = theme.sizeTransition(),
): TableOfContentsScroll = remember(state, animation) { ScrollStateScroll(state = state, animation = animation) }
