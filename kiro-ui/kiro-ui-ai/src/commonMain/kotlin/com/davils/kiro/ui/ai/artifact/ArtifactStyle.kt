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

package com.davils.kiro.ui.ai.artifact

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [Artifact] and of its actions.
 *
 * @property container the color behind the artifact.
 * @property border the border around the artifact.
 * @property shape the shape of the artifact.
 * @property headerHorizontalPadding the space at the start and the end of the header.
 * @property headerVerticalPadding the space above and below the header.
 * @property headerGap the space between the texts of the header and its actions.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property descriptionStyle the text style of the description below the title.
 * @property descriptionColor the color of the description.
 * @property dividerColor the color of the line between the header and the content.
 * @property dividerWidth the width of the line between the header and the content.
 * @property contentPadding the space around the content.
 * @property actionGap the space between two actions.
 * @property action the look of an action, a button that shows an icon.
 * @property copyIcon the icon of [ArtifactCopyAction].
 * @property copyLabel the name of [ArtifactCopyAction], said by a screen reader and shown in its tooltip.
 * @property downloadIcon the icon of [ArtifactDownloadAction].
 * @property downloadLabel the name of [ArtifactDownloadAction].
 * @property regenerateIcon the icon of [ArtifactRegenerateAction].
 * @property regenerateLabel the name of [ArtifactRegenerateAction].
 * @property closeIcon the icon of [ArtifactCloseAction].
 * @property closeLabel the name of [ArtifactCloseAction].
 * @since 1.0.0
 */
@Immutable
public class ArtifactStyle(
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val headerHorizontalPadding: Dp,
    public val headerVerticalPadding: Dp,
    public val headerGap: Dp,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val dividerColor: Color,
    public val dividerWidth: Dp,
    public val contentPadding: Dp,
    public val actionGap: Dp,
    public val action: ButtonStyle,
    public val copyIcon: IconGraphic,
    public val copyLabel: String,
    public val downloadIcon: IconGraphic,
    public val downloadLabel: String,
    public val regenerateIcon: IconGraphic,
    public val regenerateLabel: String,
    public val closeIcon: IconGraphic,
    public val closeLabel: String,
) {
    /**
     * Returns a copy of this [ArtifactStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        headerHorizontalPadding: Dp = this.headerHorizontalPadding,
        headerVerticalPadding: Dp = this.headerVerticalPadding,
        headerGap: Dp = this.headerGap,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        dividerColor: Color = this.dividerColor,
        dividerWidth: Dp = this.dividerWidth,
        contentPadding: Dp = this.contentPadding,
        actionGap: Dp = this.actionGap,
        action: ButtonStyle = this.action,
        copyIcon: IconGraphic = this.copyIcon,
        copyLabel: String = this.copyLabel,
        downloadIcon: IconGraphic = this.downloadIcon,
        downloadLabel: String = this.downloadLabel,
        regenerateIcon: IconGraphic = this.regenerateIcon,
        regenerateLabel: String = this.regenerateLabel,
        closeIcon: IconGraphic = this.closeIcon,
        closeLabel: String = this.closeLabel,
    ): ArtifactStyle = ArtifactStyle(
        container = container,
        border = border,
        shape = shape,
        headerHorizontalPadding = headerHorizontalPadding,
        headerVerticalPadding = headerVerticalPadding,
        headerGap = headerGap,
        titleStyle = titleStyle,
        titleColor = titleColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        dividerColor = dividerColor,
        dividerWidth = dividerWidth,
        contentPadding = contentPadding,
        actionGap = actionGap,
        action = action,
        copyIcon = copyIcon,
        copyLabel = copyLabel,
        downloadIcon = downloadIcon,
        downloadLabel = downloadLabel,
        regenerateIcon = regenerateIcon,
        regenerateLabel = regenerateLabel,
        closeIcon = closeIcon,
        closeLabel = closeLabel,
    )

    override fun equals(other: Any?): Boolean = other is ArtifactStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ArtifactStyle(" +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "headerHorizontalPadding=$headerHorizontalPadding, " +
        "headerVerticalPadding=$headerVerticalPadding, " +
        "headerGap=$headerGap, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "dividerColor=$dividerColor, " +
        "dividerWidth=$dividerWidth, " +
        "contentPadding=$contentPadding, " +
        "actionGap=$actionGap, " +
        "action=$action, " +
        "copyIcon=$copyIcon, " +
        "copyLabel=$copyLabel, " +
        "downloadIcon=$downloadIcon, " +
        "downloadLabel=$downloadLabel, " +
        "regenerateIcon=$regenerateIcon, " +
        "regenerateLabel=$regenerateLabel, " +
        "closeIcon=$closeIcon, " +
        "closeLabel=$closeLabel)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        shape,
        headerHorizontalPadding,
        headerVerticalPadding,
        headerGap,
        titleStyle,
        titleColor,
        descriptionStyle,
        descriptionColor,
        dividerColor,
        dividerWidth,
        contentPadding,
        actionGap,
        action,
        copyIcon,
        copyLabel,
        downloadIcon,
        downloadLabel,
        regenerateIcon,
        regenerateLabel,
        closeIcon,
        closeLabel,
    )
}
