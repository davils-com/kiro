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

package com.davils.kiro.ui.effects.tiltpin

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.theme

private const val TILT: Float = 30f
private const val BACK_SCALE: Float = 0.92f
private const val PERSPECTIVE: Float = 12f
private const val LINE_STEPS: Float = 12f
private const val DOT_STEPS: Float = 1.5f
private const val PADDING_STEPS: Float = 2.5f
private const val PADDING_VERTICAL_STEPS: Float = 1f

/**
 * Content that tilts back while a pin with a line and a label rises from its middle, when the pointer is over it or
 * the focus is inside it, such as a place on a page of locations.
 *
 * A screen reader hears [label] as the name of the content; the pin itself is decoration. While the theme asks for
 * reduced motion the content stays flat and the pin appears at once.
 *
 * @param label the text of the pin and the name of the content.
 * @param modifier the modifier of the content.
 * @param style the look and the motion.
 * @param content the content that tilts.
 * @since 1.0.0
 */
@Composable
public fun TiltPin(
    label: String,
    modifier: Modifier = Modifier,
    style: TiltPinStyle = tiltPinStyle(),
    content: @Composable () -> Unit,
) {
    val activity = rememberEffectActivity()
    val progress = remember { Animatable(initialValue = 0f) }
    val isReduced = theme.motion.isReduced
    val isEngaged = activity.isEngaged
    LaunchedEffect(key1 = isEngaged, key2 = style.rise) {
        progress.animateTo(targetValue = 1f.takeIf { isEngaged } ?: 0f, animationSpec = style.rise)
    }
    val isPinShown by remember { derivedStateOf { progress.value > 0f || activity.isEngaged } }
    val tilt = style.tilt.takeUnless { isReduced } ?: 0f
    val shrink = (1f - style.backScale).takeUnless { isReduced } ?: 0f
    val tilted = Modifier.graphicsLayer {
        val shown = progress.value
        cameraDistance = style.perspective * density
        rotationX = shown * tilt
        val scale = 1f - shown * shrink
        scaleX = scale
        scaleY = scale
    }
    val named = Modifier.semantics {
        contentDescription = label
        isTraversalGroup = true
    }
    Box(modifier = modifier.effectActivity(activity).then(named), contentAlignment = Alignment.Center) {
        Box(modifier = tilted) { content() }
        if (isPinShown) PinFigure(label = label, progress = progress, style = style)
    }
}

internal fun defaultTiltPinStyle(theme: Theme): TiltPinStyle {
    val colors = theme.colors
    return TiltPinStyle(
        tilt = TILT,
        backScale = BACK_SCALE,
        perspective = PERSPECTIVE,
        rise = theme.motion.springOf(theme.motion.springs.spatial),
        lineLength = theme.spacing(steps = LINE_STEPS),
        lineWidth = theme.borders.thin,
        lineColor = colors.content.strong,
        dotSize = theme.spacing(steps = DOT_STEPS),
        labelColor = colors.content.strong,
        labelContentColor = colors.surface.canvas,
        labelTextStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        labelPadding = PaddingValues(
            horizontal = theme.spacing(steps = PADDING_STEPS),
            vertical = theme.spacing(steps = PADDING_VERTICAL_STEPS),
        ),
        labelShape = theme.radii.shape(theme.radii.xl4),
    )
}
