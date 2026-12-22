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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.effectActivity
import com.davils.kiro.ui.effects.isRunning
import com.davils.kiro.ui.effects.rememberEffectActivity
import com.davils.kiro.ui.effects.rememberEffectClock
import com.davils.kiro.ui.effects.rememberEffectPlayback
import com.davils.kiro.ui.effects.texts.EffectsTexts
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.ArrowRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.flow.first

private const val GAP_STEPS: Float = 10f
private const val TEXT_GAP_STEPS: Float = 2f
private const val PICTURE_STEPS: Float = 48f
private const val TILT: Float = 6f
private const val BACK_SCALE: Float = 0.94f
private const val INTERVAL_DURATIONS: Int = 15

/**
 * Testimonials that change by themselves and by a previous and a next button: a stack of pictures whose current one
 * comes to the front, the name and the role of the person and their quote, whose words appear one after another.
 *
 * The next testimonial comes after the interval of the style. The change by itself rests while the pointer is over the
 * testimonials or the focus is inside them, while they are outside the window and while the theme asks for reduced
 * motion, and [playback] stops it for good; the buttons always work, and what they change is said to a screen reader.
 * The words appear at once while the motion is reduced, and a screen reader always finds the whole quote.
 *
 * @param testimonials the testimonials, in order.
 * @param modifier the modifier of the testimonials.
 * @param playback whether the testimonials change by themselves, to stop them from a button of the application.
 * @param style the look, the motion and the texts of the testimonials.
 * @param picture the picture of a testimonial; by default its image or the initials of the name.
 * @since 1.0.0
 */
@Composable
public fun AnimatedTestimonials(
    testimonials: List<Testimonial>,
    modifier: Modifier = Modifier,
    playback: EffectPlayback = rememberEffectPlayback(),
    style: AnimatedTestimonialsStyle = animatedTestimonialsStyle(),
    picture: @Composable (testimonial: Testimonial) -> Unit = { testimonial ->
        TestimonialPicture(testimonial = testimonial, style = style)
    },
) {
    if (testimonials.isEmpty()) return
    var current by remember { mutableIntStateOf(0) }
    var announcement by remember { mutableStateOf("") }
    val shown = current.coerceAtMost(testimonials.lastIndex)
    val activity = rememberEffectActivity()
    val clock = rememberEffectClock(isRunning = activity.isRunning(playback = playback, isRestedWhenEngaged = true))
    val interval = style.interval.inWholeNanoseconds
    LaunchedEffect(shown, interval, testimonials.size) {
        clock.restart()
        snapshotFlow { clock.nanos >= interval }.first { isDue -> isDue }
        current = stepOf(current = shown, by = 1, total = testimonials.size)
    }
    val move: (Int) -> Unit = { by ->
        current = stepOf(current = shown, by = by, total = testimonials.size)
        announcement = style.position(current + 1, testimonials.size)
    }
    val described = Modifier.semantics {
        contentDescription = style.label
        isTraversalGroup = true
    }
    val region = Modifier.effectActivity(activity).then(described).announced(text = announcement)
    Row(
        modifier = modifier.then(region),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TestimonialPictures(testimonials = testimonials, current = shown, style = style, picture = picture)
        TestimonialText(testimonial = testimonials[shown], style = style, onMove = move)
    }
}

@Composable
private fun TestimonialText(testimonial: Testimonial, style: AnimatedTestimonialsStyle, onMove: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(style.textGap)) {
        Text(text = testimonial.name, style = style.nameStyle, color = style.nameColor)
        Text(text = testimonial.role, style = style.roleStyle, color = style.roleColor)
        RevealedQuote(quote = testimonial.quote, style = style)
        Row(horizontalArrangement = Arrangement.spacedBy(style.textGap)) {
            val mirrored = Modifier.mirroredInRtl()
            Button(onClick = { onMove(-1) }, style = style.button) {
                Icon(icon = style.previousIcon, modifier = mirrored, contentDescription = style.previousLabel)
            }
            Button(onClick = { onMove(1) }, style = style.button) {
                Icon(icon = style.nextIcon, modifier = mirrored, contentDescription = style.nextLabel)
            }
        }
    }
}

internal fun defaultTestimonialsStyle(theme: Theme): AnimatedTestimonialsStyle {
    val colors = theme.colors
    val motion = theme.motion
    val scale = theme.typography.scale
    val texts = EffectsTexts.testimonials
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return AnimatedTestimonialsStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        textGap = theme.spacing(steps = TEXT_GAP_STEPS),
        pictureSize = theme.spacing(steps = PICTURE_STEPS),
        pictureShape = theme.radii.shape(theme.radii.xl3),
        pictureColor = colors.fill.soft,
        pictureContentColor = colors.content.subtle,
        pictureTextStyle = theme.textStyleOf(size = scale.xl4, weight = FontWeight.SemiBold),
        pictureTilt = TILT,
        backScale = BACK_SCALE,
        shuffle = motion.springOf(motion.springs.spatial),
        nameStyle = theme.textStyleOf(size = scale.lg, weight = FontWeight.SemiBold),
        nameColor = colors.content.strong,
        roleStyle = theme.textStyleOf(size = scale.sm),
        roleColor = colors.content.subtle,
        quoteStyle = theme.textStyleOf(size = scale.base),
        quoteColor = colors.content.default,
        wordStep = motion.stagger.step,
        interval = motion.durations.long * INTERVAL_DURATIONS / motion.ambient.speed.toDouble(),
        button = buttons.resolve(theme = theme, variant = ButtonVariant.Outline, size = ButtonSize.IconSm),
        previousIcon = Lucide.ArrowLeft,
        nextIcon = Lucide.ArrowRight,
        label = texts.label.text(theme.formats),
        previousLabel = texts.previous.text(theme.formats),
        nextLabel = texts.next.text(theme.formats),
        position = TestimonialsTexts(theme.formats)::position,
    )
}
