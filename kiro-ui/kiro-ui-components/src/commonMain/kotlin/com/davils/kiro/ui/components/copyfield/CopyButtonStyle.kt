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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look, the icons and the texts of a [CopyButton].
 *
 * @property button the look of the button.
 * @property copyIcon the icon while nothing was copied.
 * @property copiedIcon the icon right after the value was copied.
 * @property failedIcon the icon right after the clipboard refused the value.
 * @property copiedColor the color of [copiedIcon].
 * @property failedColor the color of [failedIcon].
 * @property copyLabel the spoken label of the button while nothing was copied.
 * @property copiedLabel the spoken label of the button right after the value was copied.
 * @property failedLabel the spoken label of the button right after the clipboard refused the value, which is announced
 * as well.
 * @property copiedAnnouncement the text that is announced after the value was copied.
 * @property feedbackDuration how long the button shows that the value was copied or refused.
 * @since 1.0.0
 */
@Immutable
public class CopyButtonStyle(
    public val button: ButtonStyle,
    public val copyIcon: IconGraphic,
    public val copiedIcon: IconGraphic,
    public val failedIcon: IconGraphic,
    public val copiedColor: Color,
    public val failedColor: Color,
    public val copyLabel: String,
    public val copiedLabel: String,
    public val failedLabel: String,
    public val copiedAnnouncement: String,
    public val feedbackDuration: Duration,
) {
    /**
     * Returns a copy of this [CopyButtonStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        button: ButtonStyle = this.button,
        copyIcon: IconGraphic = this.copyIcon,
        copiedIcon: IconGraphic = this.copiedIcon,
        failedIcon: IconGraphic = this.failedIcon,
        copiedColor: Color = this.copiedColor,
        failedColor: Color = this.failedColor,
        copyLabel: String = this.copyLabel,
        copiedLabel: String = this.copiedLabel,
        failedLabel: String = this.failedLabel,
        copiedAnnouncement: String = this.copiedAnnouncement,
        feedbackDuration: Duration = this.feedbackDuration,
    ): CopyButtonStyle = CopyButtonStyle(
        button = button,
        copyIcon = copyIcon,
        copiedIcon = copiedIcon,
        failedIcon = failedIcon,
        copiedColor = copiedColor,
        failedColor = failedColor,
        copyLabel = copyLabel,
        copiedLabel = copiedLabel,
        failedLabel = failedLabel,
        copiedAnnouncement = copiedAnnouncement,
        feedbackDuration = feedbackDuration,
    )

    override fun equals(other: Any?): Boolean = other is CopyButtonStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CopyButtonStyle(" +
        "button=$button, " +
        "copyIcon=$copyIcon, " +
        "copiedIcon=$copiedIcon, " +
        "failedIcon=$failedIcon, " +
        "copiedColor=$copiedColor, " +
        "failedColor=$failedColor, " +
        "copyLabel=$copyLabel, " +
        "copiedLabel=$copiedLabel, " +
        "failedLabel=$failedLabel, " +
        "copiedAnnouncement=$copiedAnnouncement, " +
        "feedbackDuration=$feedbackDuration)"

    private fun values(): List<Any?> = listOf(
        button,
        copyIcon,
        copiedIcon,
        failedIcon,
        copiedColor,
        failedColor,
        copyLabel,
        copiedLabel,
        failedLabel,
        copiedAnnouncement,
        feedbackDuration,
    )
}
