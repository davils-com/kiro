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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * A page that comes as pictures, which the application draws like anything else of its own. Every function can be
 * called from any thread.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface PaintedView {
    /**
     * How many pictures there were. Whenever it changes, [read] has a new one, or none any more because the page
     * ended: what was drawn before then goes away.
     *
     * @since 1.0.0
     */
    public val paints: StateFlow<Long>

    /**
     * How the pointer looks over the page.
     *
     * @since 1.0.0
     */
    public val pointer: StateFlow<ViewPointer>

    /**
     * Where the page writes what is typed, in pixels of the picture, or `null` while nothing can be written.
     *
     * @since 1.0.0
     */
    public val writing: StateFlow<ViewBounds?>

    /**
     * The choice that the page offers, or `null` for none.
     *
     * @since 1.0.0
     */
    public val menu: StateFlow<ViewMenu?>

    /**
     * Every time the keyboard wants to leave the page, because Tab went past its last element, or past its first one
     * for `true`.
     *
     * @since 1.0.0
     */
    public val exits: SharedFlow<Boolean>

    /**
     * What the user does with the page.
     *
     * @since 1.0.0
     */
    public val input: ViewInput

    /**
     * Hands out the last picture. The page paints the next one only after the first time, so a page that nobody looks
     * at costs nothing, and reading a picture again asks for nothing more.
     *
     * @param reader gets the pixels, which are gone as soon as it returns. It is not called while there are none.
     * @since 1.0.0
     */
    public fun read(reader: (ViewPixels) -> Unit)

    /**
     * Gives the page its size.
     *
     * @param width the width in pixels.
     * @param height the height in pixels.
     * @param scale how many pixels a point has.
     * @since 1.0.0
     */
    public fun resize(width: Int, height: Int, scale: Double)

    /**
     * Tells the page whether anybody sees it. A page that nobody sees goes on but does not paint.
     *
     * @param isShown whether it can be seen.
     * @since 1.0.0
     */
    public fun show(isShown: Boolean)

    /**
     * Answers the [menu].
     *
     * @param index which option of the menu the user took, or `null` for none.
     * @since 1.0.0
     */
    public fun choose(index: Int?)
}
