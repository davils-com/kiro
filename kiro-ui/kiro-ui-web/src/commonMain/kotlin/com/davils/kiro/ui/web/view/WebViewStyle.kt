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

package com.davils.kiro.ui.web.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.davils.kiro.ui.components.progress.ProgressStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a [WebView] around its page, which has a look of its own.
 *
 * @property container the color behind the page until it shows.
 * @property shape the shape the page is cut to, where the engine lets the application draw over it.
 * @property border the border around the page, or `null` for none.
 * @property focusBorder the border while the keyboard is in the page.
 * @property progress the look of the bar that shows how much is loaded.
 * @property failureIcon the icon of a page that cannot be shown.
 * @since 1.0.0
 */
@Immutable
public class WebViewStyle(
    public val container: Color,
    public val shape: Shape,
    public val border: Border?,
    public val focusBorder: Border,
    public val progress: ProgressStyle,
    public val failureIcon: IconGraphic,
) {
    /**
     * Returns a copy of this [WebViewStyle] with the given values replaced and every other value kept.
     *
     * @param container the new value of [container].
     * @param shape the new value of [shape].
     * @param border the new value of [border].
     * @param focusBorder the new value of [focusBorder].
     * @param progress the new value of [progress].
     * @param failureIcon the new value of [failureIcon].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        shape: Shape = this.shape,
        border: Border? = this.border,
        focusBorder: Border = this.focusBorder,
        progress: ProgressStyle = this.progress,
        failureIcon: IconGraphic = this.failureIcon,
    ): WebViewStyle = WebViewStyle(
        container = container,
        shape = shape,
        border = border,
        focusBorder = focusBorder,
        progress = progress,
        failureIcon = failureIcon,
    )

    override fun equals(other: Any?): Boolean = other is WebViewStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WebViewStyle(" +
        "container=$container, " +
        "shape=$shape, " +
        "border=${border ?: "null"}, " +
        "focusBorder=$focusBorder, " +
        "progress=$progress, " +
        "failureIcon=$failureIcon)"

    private fun values(): List<Any?> = listOf(container, shape, border, focusBorder, progress, failureIcon)
}
