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

package com.davils.kiro.ui.components.collapsible

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The style of a [Collapsible]: how its content enters and exits, and the size and chevron of its trigger.
 *
 * @property enter the transition that shows the content.
 * @property exit the transition that hides the content.
 * @property triggerMinHeight the smallest height of the trigger, which grows with the text scale.
 * @property triggerGap the gap between the parts of the trigger.
 * @property triggerShape the shape of the background of the trigger under the pointer.
 * @property triggerHoverColor the background of the trigger while the pointer is over it.
 * @property triggerOutset how far that background reaches beyond the start and the end of the trigger.
 * @property chevron the icon that shows whether the content is shown, drawn for hidden content.
 * @property chevronSize the width and height of the chevron.
 * @property chevronColor the color of the chevron.
 * @property chevronTurn the degrees the chevron turns by while the content is shown.
 * @property chevronAnimation the animation of the turn.
 * @since 1.0.0
 */
@Immutable
public class CollapsibleStyle(
    public val enter: EnterTransition,
    public val exit: ExitTransition,
    public val triggerMinHeight: Dp,
    public val triggerGap: Dp,
    public val triggerShape: Shape,
    public val triggerHoverColor: Color,
    public val triggerOutset: Dp,
    public val chevron: IconGraphic,
    public val chevronSize: Dp,
    public val chevronColor: Color,
    public val chevronTurn: Float,
    public val chevronAnimation: AnimationSpec<Float>,
) {
    /**
     * Returns a copy of this [CollapsibleStyle] with the given values replaced and every other value kept.
     *
     * @param enter the new value of [enter].
     * @param exit the new value of [exit].
     * @param triggerMinHeight the new value of [triggerMinHeight].
     * @param triggerGap the new value of [triggerGap].
     * @param triggerShape the new value of [triggerShape].
     * @param triggerHoverColor the new value of [triggerHoverColor].
     * @param triggerOutset the new value of [triggerOutset].
     * @param chevron the new value of [chevron].
     * @param chevronSize the new value of [chevronSize].
     * @param chevronColor the new value of [chevronColor].
     * @param chevronTurn the new value of [chevronTurn].
     * @param chevronAnimation the new value of [chevronAnimation].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        enter: EnterTransition = this.enter,
        exit: ExitTransition = this.exit,
        triggerMinHeight: Dp = this.triggerMinHeight,
        triggerGap: Dp = this.triggerGap,
        triggerShape: Shape = this.triggerShape,
        triggerHoverColor: Color = this.triggerHoverColor,
        triggerOutset: Dp = this.triggerOutset,
        chevron: IconGraphic = this.chevron,
        chevronSize: Dp = this.chevronSize,
        chevronColor: Color = this.chevronColor,
        chevronTurn: Float = this.chevronTurn,
        chevronAnimation: AnimationSpec<Float> = this.chevronAnimation,
    ): CollapsibleStyle = CollapsibleStyle(
        enter = enter,
        exit = exit,
        triggerMinHeight = triggerMinHeight,
        triggerGap = triggerGap,
        triggerShape = triggerShape,
        triggerHoverColor = triggerHoverColor,
        triggerOutset = triggerOutset,
        chevron = chevron,
        chevronSize = chevronSize,
        chevronColor = chevronColor,
        chevronTurn = chevronTurn,
        chevronAnimation = chevronAnimation,
    )

    override fun equals(other: Any?): Boolean = other is CollapsibleStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CollapsibleStyle(" +
        "enter=$enter, " +
        "exit=$exit, " +
        "triggerMinHeight=$triggerMinHeight, " +
        "triggerGap=$triggerGap, " +
        "triggerShape=$triggerShape, " +
        "triggerHoverColor=$triggerHoverColor, " +
        "triggerOutset=$triggerOutset, " +
        "chevron=$chevron, " +
        "chevronSize=$chevronSize, " +
        "chevronColor=$chevronColor, " +
        "chevronTurn=$chevronTurn, " +
        "chevronAnimation=$chevronAnimation)"

    private fun values(): List<Any?> = listOf(
        enter,
        exit,
        triggerMinHeight,
        triggerGap,
        triggerShape,
        triggerHoverColor,
        triggerOutset,
        chevron,
        chevronSize,
        chevronColor,
        chevronTurn,
        chevronAnimation,
    )
}
