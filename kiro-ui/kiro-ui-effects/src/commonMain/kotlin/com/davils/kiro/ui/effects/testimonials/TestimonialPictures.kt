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

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.effects.animatedtooltip.initialsOf

@Composable
internal fun TestimonialPictures(
    testimonials: List<Testimonial>,
    current: Int,
    style: AnimatedTestimonialsStyle,
    picture: @Composable (testimonial: Testimonial) -> Unit,
) {
    Box(modifier = Modifier.size(style.pictureSize.scaledWithText()).clearAndSetSemantics {}) {
        testimonials.forEachIndexed { index, testimonial ->
            val isCurrent = index == current
            val turn by animateFloatAsState(
                targetValue = 0f.takeIf { isCurrent } ?: tiltOf(index = index, tilt = style.pictureTilt),
                animationSpec = style.shuffle,
            )
            val scale by animateFloatAsState(
                targetValue = 1f.takeIf { isCurrent } ?: style.backScale,
                animationSpec = style.shuffle,
            )
            val layer = Modifier
                .zIndex(1f.takeIf { isCurrent } ?: 0f)
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = turn
                    scaleX = scale
                    scaleY = scale
                    shape = style.pictureShape
                    clip = true
                }
            Box(modifier = layer) { picture(testimonial) }
        }
    }
}

@Composable
internal fun TestimonialPicture(testimonial: Testimonial, style: AnimatedTestimonialsStyle) {
    val image = testimonial.picture
    val backdrop = Modifier.fillMaxSize().surface(shape = style.pictureShape, color = style.pictureColor)
    Box(modifier = backdrop, contentAlignment = Alignment.Center) {
        if (image != null) {
            Image(
                painter = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        if (image == null) Initials(name = testimonial.name, style = style)
    }
}

@Composable
private fun Initials(name: String, style: AnimatedTestimonialsStyle) {
    val measurer = rememberTextMeasurer()
    val drawn = Modifier
        .fillMaxSize()
        .drawWithCache {
            val text = initialsOf(name)
            val look = style.pictureTextStyle.copy(color = style.pictureContentColor)
            val layout = measurer.measure(text = text, style = look)
            val corner = Offset(x = (size.width - layout.size.width) / 2f, y = (size.height - layout.size.height) / 2f)
            onDrawBehind { drawText(textLayoutResult = layout, topLeft = corner) }
        }
    Spacer(modifier = drawn)
}
