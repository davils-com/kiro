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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import com.davils.kiro.ui.effects.theme
import kotlin.math.ceil

@Composable
internal fun RevealedQuote(quote: String, style: AnimatedTestimonialsStyle, modifier: Modifier = Modifier) {
    val ends = remember(quote) { wordEndsOf(quote) }
    val shown = remember(quote) { Animatable(initialValue = 0f) }
    val reveal = remember { QuoteReveal() }
    val isReduced = theme.motion.isReduced
    LaunchedEffect(key1 = shown, key2 = isReduced) {
        val total = ends.size.toFloat()
        val millis = (style.wordStep * ends.size).inWholeMilliseconds.toInt()
        val spec = snap<Float>().takeIf { isReduced } ?: tween(durationMillis = millis, easing = LinearEasing)
        shown.animateTo(targetValue = total, animationSpec = spec)
    }
    val revealing = Modifier.drawWithContent {
        val words = ceil(shown.value).toInt()
        val path = reveal.pathOf(words = words, ends = ends)
        if (path == null) drawContent()
        if (path != null) clipPath(path = path) { this@drawWithContent.drawContent() }
    }
    BasicText(
        text = quote,
        modifier = modifier.then(revealing),
        style = style.quoteStyle.copy(color = style.quoteColor),
        onTextLayout = { layout -> reveal.layout = layout },
    )
}
