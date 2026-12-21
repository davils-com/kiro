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

package com.davils.kiro.ui.components.passwordinput

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.inputgroup.InputGroupStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [PasswordInput].
 *
 * @property group the look of the field, which is an input group.
 * @property toggle the look of the button that shows or hides the password.
 * @property showIcon the icon of the button while the password is hidden.
 * @property hideIcon the icon of the button while the password is shown.
 * @property showLabel the spoken label of the button while the password is hidden.
 * @property hideLabel the spoken label of the button while the password is shown.
 * @since 1.0.0
 */
@Immutable
public class PasswordInputStyle(
    public val group: InputGroupStyle,
    public val toggle: ButtonStyle,
    public val showIcon: IconGraphic,
    public val hideIcon: IconGraphic,
    public val showLabel: String,
    public val hideLabel: String,
) {
    /**
     * Returns a copy of this [PasswordInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        group: InputGroupStyle = this.group,
        toggle: ButtonStyle = this.toggle,
        showIcon: IconGraphic = this.showIcon,
        hideIcon: IconGraphic = this.hideIcon,
        showLabel: String = this.showLabel,
        hideLabel: String = this.hideLabel,
    ): PasswordInputStyle = PasswordInputStyle(
        group = group,
        toggle = toggle,
        showIcon = showIcon,
        hideIcon = hideIcon,
        showLabel = showLabel,
        hideLabel = hideLabel,
    )

    override fun equals(other: Any?): Boolean = other is PasswordInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PasswordInputStyle(" +
        "group=$group, " +
        "toggle=$toggle, " +
        "showIcon=$showIcon, " +
        "hideIcon=$hideIcon, " +
        "showLabel=$showLabel, " +
        "hideLabel=$hideLabel)"

    private fun values(): List<Any?> = listOf(
        group,
        toggle,
        showIcon,
        hideIcon,
        showLabel,
        hideLabel,
    )
}
