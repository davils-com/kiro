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

package com.davils.kiro.ui.ai.micselector

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.combobox.ComboboxStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [MicSelector].
 *
 * @property combobox the look of the field that picks the microphone.
 * @property permissionGap the space between the icon, the text and the button of the request for access.
 * @property permissionPadding the space around the request for access.
 * @property permissionShape the shape of the request for access.
 * @property permissionContainer the color behind the request for access.
 * @property permissionBorder the border of the request for access.
 * @property permissionIcon the icon of the request for access.
 * @property permissionIconSize the size of the icon of the request for access.
 * @property permissionIconColor the color of the icon of the request for access.
 * @property permissionTextStyle the text style of the request for access.
 * @property permissionTextColor the color of the text of the request for access.
 * @property allow the look of the button that asks for access.
 * @property label the name of the field, which a screen reader says.
 * @property placeholder the text of the field while no microphone is picked.
 * @property emptyText the text of the menu when no microphone matches the search.
 * @property noDevicesText the text of the field when the caller found no microphone.
 * @property permissionText the text that asks for access to the microphones.
 * @property allowLabel the text of the button that asks for access.
 * @property deviceName writes the name of a microphone, marking the default one.
 * @since 1.0.0
 */
@Immutable
public class MicSelectorStyle(
    public val combobox: ComboboxStyle,
    public val permissionGap: Dp,
    public val permissionPadding: Dp,
    public val permissionShape: Shape,
    public val permissionContainer: Color,
    public val permissionBorder: Border,
    public val permissionIcon: IconGraphic,
    public val permissionIconSize: Dp,
    public val permissionIconColor: Color,
    public val permissionTextStyle: TextStyle,
    public val permissionTextColor: Color,
    public val allow: ButtonStyle,
    public val label: String,
    public val placeholder: String,
    public val emptyText: String,
    public val noDevicesText: String,
    public val permissionText: String,
    public val allowLabel: String,
    public val deviceName: (microphone: Microphone) -> String,
) {
    /**
     * Returns a copy of this [MicSelectorStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        combobox: ComboboxStyle = this.combobox,
        permissionGap: Dp = this.permissionGap,
        permissionPadding: Dp = this.permissionPadding,
        permissionShape: Shape = this.permissionShape,
        permissionContainer: Color = this.permissionContainer,
        permissionBorder: Border = this.permissionBorder,
        permissionIcon: IconGraphic = this.permissionIcon,
        permissionIconSize: Dp = this.permissionIconSize,
        permissionIconColor: Color = this.permissionIconColor,
        permissionTextStyle: TextStyle = this.permissionTextStyle,
        permissionTextColor: Color = this.permissionTextColor,
        allow: ButtonStyle = this.allow,
        label: String = this.label,
        placeholder: String = this.placeholder,
        emptyText: String = this.emptyText,
        noDevicesText: String = this.noDevicesText,
        permissionText: String = this.permissionText,
        allowLabel: String = this.allowLabel,
        deviceName: (microphone: Microphone) -> String = this.deviceName,
    ): MicSelectorStyle = MicSelectorStyle(
        combobox = combobox,
        permissionGap = permissionGap,
        permissionPadding = permissionPadding,
        permissionShape = permissionShape,
        permissionContainer = permissionContainer,
        permissionBorder = permissionBorder,
        permissionIcon = permissionIcon,
        permissionIconSize = permissionIconSize,
        permissionIconColor = permissionIconColor,
        permissionTextStyle = permissionTextStyle,
        permissionTextColor = permissionTextColor,
        allow = allow,
        label = label,
        placeholder = placeholder,
        emptyText = emptyText,
        noDevicesText = noDevicesText,
        permissionText = permissionText,
        allowLabel = allowLabel,
        deviceName = deviceName,
    )

    override fun equals(other: Any?): Boolean = other is MicSelectorStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MicSelectorStyle(" +
        "combobox=$combobox, " +
        "permissionGap=$permissionGap, " +
        "permissionPadding=$permissionPadding, " +
        "permissionShape=$permissionShape, " +
        "permissionContainer=$permissionContainer, " +
        "permissionBorder=$permissionBorder, " +
        "permissionIcon=$permissionIcon, " +
        "permissionIconSize=$permissionIconSize, " +
        "permissionIconColor=$permissionIconColor, " +
        "permissionTextStyle=$permissionTextStyle, " +
        "permissionTextColor=$permissionTextColor, " +
        "allow=$allow, " +
        "label=$label, " +
        "placeholder=$placeholder, " +
        "emptyText=$emptyText, " +
        "noDevicesText=$noDevicesText, " +
        "permissionText=$permissionText, " +
        "allowLabel=$allowLabel, " +
        "deviceName=$deviceName)"

    private fun values(): List<Any?> = listOf(
        combobox,
        permissionGap,
        permissionPadding,
        permissionShape,
        permissionContainer,
        permissionBorder,
        permissionIcon,
        permissionIconSize,
        permissionIconColor,
        permissionTextStyle,
        permissionTextColor,
        allow,
        label,
        placeholder,
        emptyText,
        noDevicesText,
        permissionText,
        allowLabel,
        deviceName,
    )
}
