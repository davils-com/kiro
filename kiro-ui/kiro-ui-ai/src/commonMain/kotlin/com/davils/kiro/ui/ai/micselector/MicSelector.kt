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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.combobox.Combobox
import com.davils.kiro.ui.components.combobox.ComboboxOptions
import com.davils.kiro.ui.components.combobox.ComboboxStyles
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.select.SelectSize
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MicOff

/**
 * A field that picks one of the microphones the caller found, or a request for access while the caller has none.
 *
 * Kiro looks for no device and asks the platform for nothing: the caller lists [devices], says whether it
 * [hasPermission] and asks the platform in [onRequestPermission]. The default microphone is marked in its name, and
 * the menu searches the names like the combobox of the theme.
 *
 * @param devices the microphones the caller found.
 * @param selected the picked microphone, or `null` while none is picked.
 * @param onSelectedChange called with the microphone the user picks.
 * @param modifier the modifier of the field or of the request for access.
 * @param hasPermission whether the caller may list the microphones; when not, a request for access shows instead.
 * @param onRequestPermission called when the user asks to allow access, or `null` to show no button for it.
 * @param style the look and the texts of the mic selector.
 * @since 1.0.0
 */
@Composable
public fun MicSelector(
    devices: List<Microphone>,
    selected: Microphone?,
    onSelectedChange: (Microphone) -> Unit,
    modifier: Modifier = Modifier,
    hasPermission: Boolean = true,
    onRequestPermission: (() -> Unit)? = null,
    style: MicSelectorStyle = micSelectorStyle(),
) {
    if (!hasPermission) {
        PermissionRequest(modifier = modifier, onRequestPermission = onRequestPermission, style = style)
        return
    }
    val placeholder = style.noDevicesText.takeIf { devices.isEmpty() } ?: style.placeholder
    NamedControl(name = style.label) {
        Combobox(
            items = devices,
            selected = selected,
            onSelectedChange = onSelectedChange,
            label = style.deviceName,
            modifier = modifier,
            options = ComboboxOptions(placeholder = placeholder, emptyText = style.emptyText),
            style = style.combobox,
        )
    }
}

@Composable
private fun PermissionRequest(modifier: Modifier, onRequestPermission: (() -> Unit)?, style: MicSelectorStyle) {
    val face = Modifier.surface(
        shape = style.permissionShape,
        color = style.permissionContainer,
        border = style.permissionBorder,
    )
    Row(
        modifier = modifier.then(face).padding(style.permissionPadding),
        horizontalArrangement = Arrangement.spacedBy(style.permissionGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon = style.permissionIcon,
            contentDescription = null,
            style = IconStyle(size = style.permissionIconSize, color = style.permissionIconColor),
        )
        Text(
            text = style.permissionText,
            modifier = Modifier.weight(1f, fill = false),
            style = style.permissionTextStyle,
            color = style.permissionTextColor,
        )
        if (onRequestPermission != null) {
            Button(onClick = onRequestPermission, style = style.allow) { Text(style.allowLabel) }
        }
    }
}

internal fun defaultMicSelectorStyle(theme: Theme): MicSelectorStyle {
    val colors = theme.colors
    return MicSelectorStyle(
        combobox = ComboboxStyles.Default.resolve(theme = theme, size = SelectSize.Default),
        permissionGap = theme.sizes.md.gap,
        permissionPadding = theme.sizes.md.padding,
        permissionShape = theme.radii.shape(theme.radii.md),
        permissionContainer = colors.surface.sunken,
        permissionBorder = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        permissionIcon = Lucide.MicOff,
        permissionIconSize = theme.sizes.md.icon,
        permissionIconColor = colors.content.subtle,
        permissionTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        permissionTextColor = colors.content.default,
        allow = ButtonStyles.Default.resolve(theme = theme, variant = ButtonVariant.Outline, size = ButtonSize.Sm),
        label = AiTexts.micSelector.label.text(theme.formats),
        placeholder = AiTexts.micSelector.placeholder.text(theme.formats),
        emptyText = AiTexts.micSelector.empty.text(theme.formats),
        noDevicesText = AiTexts.micSelector.none.text(theme.formats),
        permissionText = AiTexts.micSelector.permission.text(theme.formats),
        allowLabel = AiTexts.micSelector.allow.text(theme.formats),
        deviceName = MicSelectorText(theme.formats)::deviceName,
    )
}
