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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle

/**
 * Shows the icon of a [DropZone], which changes while the area shows a refusal.
 *
 * @param modifier the modifier of the icon.
 * @param icon the icon; by default the one of the style for the state of the area.
 * @since 1.0.0
 */
@Composable
public fun DropZoneScope.DropZoneIcon(
    modifier: Modifier = Modifier,
    icon: IconGraphic = style.refusedIcon.takeIf { status == DropZoneStatus.Refused } ?: style.idleIcon,
) {
    Icon(
        icon = icon,
        contentDescription = null,
        modifier = modifier,
        style = IconStyle(size = style.iconSize, color = colors.icon),
    )
}

/**
 * Shows the title of a [DropZone], which a screen reader announces when it changes.
 *
 * @param modifier the modifier of the title.
 * @param text the title; by default the one of the style for the state of the area.
 * @since 1.0.0
 */
@Composable
public fun DropZoneScope.DropZoneTitle(modifier: Modifier = Modifier, text: String = style.titleOf(status)) {
    Text(
        text = text,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = style.titleStyle,
        color = colors.content,
    )
}

/**
 * Shows the description of a [DropZone], such as the kinds and the largest size of the files it takes.
 *
 * @param modifier the modifier of the description.
 * @param text the description; by default the one of the style, which names the choice when there is one.
 * @since 1.0.0
 */
@Composable
public fun DropZoneScope.DropZoneDescription(
    modifier: Modifier = Modifier,
    text: String = style.browseDescription.takeIf { isBrowsable } ?: style.description,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.descriptionStyle,
        color = style.descriptionColor,
    )
}

private fun DropZoneStyle.titleOf(status: DropZoneStatus): String = when (status) {
    DropZoneStatus.Over -> overTitle
    DropZoneStatus.Refused -> refusedTitle
    DropZoneStatus.Idle, DropZoneStatus.Active, DropZoneStatus.Disabled -> title
}
