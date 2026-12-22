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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Copy
import com.davils.kiro.ui.icons.lucide.Download
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.RefreshCw
import com.davils.kiro.ui.icons.lucide.X

/**
 * A container for something an assistant generated, such as a document, a piece of code or a picture: a header with
 * its title, an optional description and actions, a line, and the content below.
 *
 * The title is announced as a heading. The actions are a slot, so that the caller decides what an artifact offers;
 * [ArtifactCopyAction], [ArtifactDownloadAction], [ArtifactRegenerateAction] and [ArtifactCloseAction] are the common
 * ones, and [ArtifactAction] makes any other.
 *
 * @param title the title of the artifact.
 * @param modifier the modifier of the artifact.
 * @param description a short description below the title, or an empty text for none.
 * @param style the look of the artifact.
 * @param actions the actions at the end of the header, laid out in a row.
 * @param content the content of the artifact, laid out in a column below the header.
 * @since 1.0.0
 */
@Composable
public fun Artifact(
    title: String,
    modifier: Modifier = Modifier,
    description: String = "",
    style: ArtifactStyle = artifactStyle(),
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.then(
            Modifier
                .surface(shape = style.shape, color = style.container, border = style.border)
                .clip(style.shape),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = style.headerHorizontalPadding, vertical = style.headerVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(style.headerGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = style.titleStyle,
                    color = style.titleColor,
                )
                if (description.isNotEmpty()) {
                    Text(text = description, style = style.descriptionStyle, color = style.descriptionColor)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(style.actionGap),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(style.dividerWidth)
                .background(style.dividerColor),
        )
        Column(modifier = Modifier.fillMaxWidth().padding(style.contentPadding), content = content)
    }
}

/**
 * An action in the header of an [Artifact]: a quiet button that shows an icon, names itself to a screen reader and
 * shows its name in a tooltip.
 *
 * @param icon the icon of the action.
 * @param label the name of the action.
 * @param onClick called when the action is clicked or chosen with the keyboard.
 * @param modifier the modifier of the button.
 * @param enabled whether the action can be used.
 * @param style the look of the artifact, whose [ArtifactStyle.action] the button takes.
 * @since 1.0.0
 */
@Composable
public fun ArtifactAction(
    icon: IconGraphic,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: ArtifactStyle = artifactStyle(),
) {
    Tooltip(tooltip = { Text(text = label) }, modifier = modifier) {
        Button(
            onClick = onClick,
            modifier = Modifier.semantics { contentDescription = label },
            enabled = enabled,
            style = style.action,
        ) { Icon(icon = icon, placement = IconPlacement.Inline) }
    }
}

/**
 * The action of an [Artifact] that copies its content; what copying means is up to [onClick].
 *
 * @param onClick called when the action is used.
 * @param modifier the modifier of the button.
 * @param style the look of the artifact, which also gives the icon and the name of the action.
 * @since 1.0.0
 */
@Composable
public fun ArtifactCopyAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArtifactStyle = artifactStyle(),
) {
    ArtifactAction(
        icon = style.copyIcon,
        label = style.copyLabel,
        onClick = onClick,
        modifier = modifier,
        style = style,
    )
}

/**
 * The action of an [Artifact] that downloads it; where it goes is up to [onClick].
 *
 * @param onClick called when the action is used.
 * @param modifier the modifier of the button.
 * @param style the look of the artifact, which also gives the icon and the name of the action.
 * @since 1.0.0
 */
@Composable
public fun ArtifactDownloadAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArtifactStyle = artifactStyle(),
) {
    ArtifactAction(
        icon = style.downloadIcon,
        label = style.downloadLabel,
        onClick = onClick,
        modifier = modifier,
        style = style,
    )
}

/**
 * The action of an [Artifact] that asks the assistant to generate it again.
 *
 * @param onClick called when the action is used.
 * @param modifier the modifier of the button.
 * @param style the look of the artifact, which also gives the icon and the name of the action.
 * @since 1.0.0
 */
@Composable
public fun ArtifactRegenerateAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArtifactStyle = artifactStyle(),
) {
    ArtifactAction(
        icon = style.regenerateIcon,
        label = style.regenerateLabel,
        onClick = onClick,
        modifier = modifier,
        style = style,
    )
}

/**
 * The action of an [Artifact] that closes it; the caller removes the artifact in [onClick].
 *
 * @param onClick called when the action is used.
 * @param modifier the modifier of the button.
 * @param style the look of the artifact, which also gives the icon and the name of the action.
 * @since 1.0.0
 */
@Composable
public fun ArtifactCloseAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArtifactStyle = artifactStyle(),
) {
    ArtifactAction(
        icon = style.closeIcon,
        label = style.closeLabel,
        onClick = onClick,
        modifier = modifier,
        style = style,
    )
}

internal fun defaultArtifactStyle(theme: Theme): ArtifactStyle {
    val scale = theme.typography.scale
    val colors = theme.colors
    return ArtifactStyle(
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        shape = theme.radii.shape(theme.radii.lg),
        headerHorizontalPadding = theme.sizes.md.padding,
        headerVerticalPadding = theme.spacing(steps = 2f),
        headerGap = theme.sizes.md.gap,
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        titleColor = colors.content.strong,
        descriptionStyle = theme.textStyleOf(size = scale.xs),
        descriptionColor = colors.content.subtle,
        dividerColor = colors.stroke.hairline,
        dividerWidth = theme.borders.thin,
        contentPadding = theme.sizes.md.padding,
        actionGap = theme.spacing(steps = 0.5f),
        action = ButtonStyles.Default.resolve(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm),
        copyIcon = Lucide.Copy,
        copyLabel = AiTexts.artifact.copy.text(theme.formats),
        downloadIcon = Lucide.Download,
        downloadLabel = AiTexts.artifact.download.text(theme.formats),
        regenerateIcon = Lucide.RefreshCw,
        regenerateLabel = AiTexts.artifact.regenerate.text(theme.formats),
        closeIcon = Lucide.X,
        closeLabel = AiTexts.artifact.close.text(theme.formats),
    )
}
