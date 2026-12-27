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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.dialog.DialogStyle
import com.davils.kiro.ui.components.sheet.SheetStyle
import kotlin.time.Duration

/**
 * The look and the motion of an [Outlet]: how a page follows the change of its stack, and the dialogs and sheets that
 * show the entries above the page.
 *
 * A push slides the new page in from the end and the old one out to the start, a pop the other way round, a
 * replacement fades between the two and a reset fades and scales the new page in. With reduced motion of the theme
 * the outlet changes pages at once.
 *
 * @property duration the duration of the transition between two pages.
 * @property easing the easing of the transition between two pages.
 * @property slideFraction the fraction of the width of the outlet a page slides on a push or a pop.
 * @property initialAlpha the alpha a page fades in from and out to.
 * @property initialScale the scale a page grows from on a reset.
 * @property overlayExit how long a dialog or a sheet that left the stack stays at most to play the exit of its style;
 *   it takes no key and no click anymore.
 * @property dialog the style of the dialog that shows an entry of a dialog destination.
 * @property sheet the style of the sheet that shows an entry of a sheet destination.
 * @property isCloseButtonShown whether the dialogs and sheets show their close button.
 * @since 1.0.0
 */
@Immutable
public class OutletStyle(
    public val duration: Duration,
    public val easing: Easing,
    public val slideFraction: Float,
    public val initialAlpha: Float,
    public val initialScale: Float,
    public val overlayExit: Duration,
    public val dialog: DialogStyle,
    public val sheet: SheetStyle,
    public val isCloseButtonShown: Boolean,
) {
    /**
     * Returns a copy of this [OutletStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        duration: Duration = this.duration,
        easing: Easing = this.easing,
        slideFraction: Float = this.slideFraction,
        initialAlpha: Float = this.initialAlpha,
        initialScale: Float = this.initialScale,
        overlayExit: Duration = this.overlayExit,
        dialog: DialogStyle = this.dialog,
        sheet: SheetStyle = this.sheet,
        isCloseButtonShown: Boolean = this.isCloseButtonShown,
    ): OutletStyle = OutletStyle(
        duration = duration,
        easing = easing,
        slideFraction = slideFraction,
        initialAlpha = initialAlpha,
        initialScale = initialScale,
        overlayExit = overlayExit,
        dialog = dialog,
        sheet = sheet,
        isCloseButtonShown = isCloseButtonShown,
    )

    override fun equals(other: Any?): Boolean = other is OutletStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "OutletStyle(" +
        "duration=$duration, " +
        "easing=$easing, " +
        "slideFraction=$slideFraction, " +
        "initialAlpha=$initialAlpha, " +
        "initialScale=$initialScale, " +
        "overlayExit=$overlayExit, " +
        "dialog=$dialog, " +
        "sheet=$sheet, " +
        "isCloseButtonShown=$isCloseButtonShown)"

    private fun values(): List<Any?> = listOf(
        duration,
        easing,
        slideFraction,
        initialAlpha,
        initialScale,
        overlayExit,
        dialog,
        sheet,
        isCloseButtonShown,
    )
}
