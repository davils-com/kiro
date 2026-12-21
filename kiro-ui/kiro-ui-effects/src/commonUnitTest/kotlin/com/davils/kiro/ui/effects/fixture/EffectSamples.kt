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

package com.davils.kiro.ui.effects.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.animatedbeam.AnimatedBeamStyles
import com.davils.kiro.ui.effects.animatedcursor.AnimatedCursorStyles
import com.davils.kiro.ui.effects.animatedtooltip.AnimatedTooltipStyles
import com.davils.kiro.ui.effects.cursor.CursorStyles
import com.davils.kiro.ui.effects.hello.HelloEffectStyles
import com.davils.kiro.ui.effects.marquee.MarqueeStyles
import com.davils.kiro.ui.effects.motionhighlight.MotionHighlightStyles
import com.davils.kiro.ui.effects.pixelimage.PixelImageStyles
import com.davils.kiro.ui.effects.testimonials.AnimatedTestimonialsStyles
import com.davils.kiro.ui.effects.ticker.TickerStyles
import com.davils.kiro.ui.effects.tiltcard.TiltCardStyles
import com.davils.kiro.ui.effects.tiltmarquee.TiltMarqueeStyles
import com.davils.kiro.ui.effects.tiltpin.TiltPinStyles

internal fun effectSamples(): List<ValueSample> {
    val theme = Theme.light()
    return scrollingSamples(theme) + pointingSamples(theme) + revealingSamples(theme) + tiltingSamples(theme)
}

private fun scrollingSamples(theme: Theme): List<ValueSample> {
    val marquee = MarqueeStyles.Default.resolve(theme)
    val ticker = TickerStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "MarqueeStyle", value = marquee, copy = marquee.copy(), changed = marquee.copy(gap = 1.dp)),
        ValueSample(name = "TickerStyle", value = ticker, copy = ticker.copy(), changed = ticker.copy(gap = 1.dp)),
    )
}

private fun pointingSamples(theme: Theme): List<ValueSample> {
    val highlight = MotionHighlightStyles.Default.resolve(theme)
    val beam = AnimatedBeamStyles.Default.resolve(theme)
    val cursor = AnimatedCursorStyles.Default.resolve(theme)
    val pointer = CursorStyles.Default.resolve(theme)
    val tooltip = AnimatedTooltipStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "MotionHighlightStyle",
            value = highlight,
            copy = highlight.copy(),
            changed = highlight.copy(radius = 1.dp),
        ),
        ValueSample(name = "AnimatedBeamStyle", value = beam, copy = beam.copy(), changed = beam.copy(length = 1f)),
        ValueSample(
            name = "AnimatedCursorStyle",
            value = cursor,
            copy = cursor.copy(),
            changed = cursor.copy(pointerSize = 1.dp),
        ),
        ValueSample(name = "CursorStyle", value = pointer, copy = pointer.copy(), changed = pointer.copy(gap = 1.dp)),
        ValueSample(
            name = "AnimatedTooltipStyle",
            value = tooltip,
            copy = tooltip.copy(),
            changed = tooltip.copy(lean = 1f),
        ),
    )
}

private fun revealingSamples(theme: Theme): List<ValueSample> {
    val testimonials = AnimatedTestimonialsStyles.Default.resolve(theme)
    val hello = HelloEffectStyles.Default.resolve(theme)
    val pixels = PixelImageStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "AnimatedTestimonialsStyle",
            value = testimonials,
            copy = testimonials.copy(),
            changed = testimonials.copy(gap = 1.dp),
        ),
        ValueSample(name = "HelloEffectStyle", value = hello, copy = hello.copy(), changed = hello.copy(height = 1.dp)),
        ValueSample(name = "PixelImageStyle", value = pixels, copy = pixels.copy(), changed = pixels.copy(rows = 1)),
    )
}

private fun tiltingSamples(theme: Theme): List<ValueSample> {
    val card = TiltCardStyles.Default.resolve(theme)
    val pin = TiltPinStyles.Default.resolve(theme)
    val plane = TiltMarqueeStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "TiltCardStyle", value = card, copy = card.copy(), changed = card.copy(tilt = 1f)),
        ValueSample(name = "TiltPinStyle", value = pin, copy = pin.copy(), changed = pin.copy(tilt = 1f)),
        ValueSample(name = "TiltMarqueeStyle", value = plane, copy = plane.copy(), changed = plane.copy(columns = 1)),
    )
}
