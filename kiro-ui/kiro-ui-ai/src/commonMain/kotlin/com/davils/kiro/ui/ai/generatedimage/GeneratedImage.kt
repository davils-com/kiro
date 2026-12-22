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

package com.davils.kiro.ui.ai.generatedimage

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.skeleton.Skeleton
import com.davils.kiro.ui.components.skeleton.SkeletonShape
import com.davils.kiro.ui.components.skeleton.SkeletonStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ImageSparkles
import com.davils.kiro.ui.icons.lucide.Lucide

private const val SQUARE: Float = 1f

/**
 * Shows a picture that an assistant generated, with a calm placeholder while it is generated and a row of actions
 * below, such as [com.davils.kiro.ui.ai.artifact.ArtifactDownloadAction] and
 * [com.davils.kiro.ui.ai.artifact.ArtifactRegenerateAction].
 *
 * Kiro generates and loads nothing: the caller hands in the picture once it has it, and `null` until then. The frame
 * takes the proportions of the picture, and those of the style while there is none.
 *
 * @param painter the picture, or `null` while it is generated.
 * @param description the alternative text of the picture, which a screen reader says.
 * @param modifier the modifier of the generated image.
 * @param style the look and the texts of the generated image.
 * @param actions the actions below the picture, laid out in a row at its end, or `null` for none.
 * @since 1.0.0
 */
@Composable
public fun GeneratedImage(
    painter: Painter?,
    description: String,
    modifier: Modifier = Modifier,
    style: GeneratedImageStyle = generatedImageStyle(),
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val ratio = painter?.run { ratioOf(intrinsicSize) } ?: style.aspectRatio
    GeneratedImage(
        description = description,
        isLoading = painter == null,
        modifier = modifier,
        style = style.copy(aspectRatio = ratio),
        actions = actions,
    ) {
        painter?.let { picture ->
            Image(
                painter = picture,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

/**
 * Shows a picture that an assistant generated through a slot, such as a picture another library loads, with a calm
 * placeholder while it is generated and a row of actions below.
 *
 * The frame has the proportions of [GeneratedImageStyle.aspectRatio], and the slot fills it. A screen reader says
 * [description] for the whole frame, never the content of the slot.
 *
 * @param description the alternative text of the picture, which a screen reader says.
 * @param isLoading whether the picture is still generated, which shows the placeholder instead of the slot.
 * @param modifier the modifier of the generated image.
 * @param style the look and the texts of the generated image.
 * @param actions the actions below the picture, laid out in a row at its end, or `null` for none.
 * @param content the picture, which fills the frame.
 * @since 1.0.0
 */
@Composable
public fun GeneratedImage(
    description: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    style: GeneratedImageStyle = generatedImageStyle(),
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.actionsSpacing)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(style.aspectRatio)
                .surface(shape = style.shape, color = style.placeholderColor, border = style.border)
                .clip(style.shape),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) Placeholder(style = style)
            if (!isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clearAndSetSemantics {
                            contentDescription = description
                            role = Role.Image
                        },
                    contentAlignment = Alignment.Center,
                    content = content,
                )
            }
        }
        actions?.let { row ->
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(style.actionsGap),
                verticalAlignment = Alignment.CenterVertically,
                content = row,
            )
        }
    }
}

@Composable
private fun BoxScope.Placeholder(style: GeneratedImageStyle) {
    Skeleton(modifier = Modifier.matchParentSize(), shape = SkeletonShape.Rectangle, style = style.skeleton)
    Column(
        modifier = Modifier.announced(text = style.loadingText),
        verticalArrangement = Arrangement.spacedBy(style.loadingGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon = style.loadingIcon,
            contentDescription = null,
            style = IconStyle(size = style.loadingIconSize.scaledWithText(), color = style.loadingColor),
        )
        Text(text = style.loadingText, style = style.loadingTextStyle, color = style.loadingColor)
    }
}

private fun ratioOf(size: Size): Float? = (size.width / size.height).takeIf { ratio -> ratio.isFinite() && ratio > 0f }

internal fun defaultGeneratedImageStyle(theme: Theme): GeneratedImageStyle = GeneratedImageStyle(
    shape = theme.radii.shape(theme.radii.lg),
    border = Border(width = theme.borders.thin, color = theme.colors.stroke.hairline),
    placeholderColor = theme.colors.fill.soft,
    aspectRatio = SQUARE,
    skeleton = SkeletonStyles.Default.resolve(theme),
    loadingIcon = Lucide.ImageSparkles,
    loadingIconSize = theme.sizes.lg.icon,
    loadingColor = theme.colors.content.subtle,
    loadingText = AiTexts.generatedImage.loading.text(theme.formats),
    loadingTextStyle = theme.textStyleOf(size = theme.typography.scale.xs),
    loadingGap = theme.sizes.sm.gap,
    actionsGap = theme.spacing(steps = 0.5f),
    actionsSpacing = theme.spacing(steps = 2f),
)
