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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.rememberEffectPlayback
import com.davils.kiro.ui.effects.testimonials.AnimatedTestimonials
import com.davils.kiro.ui.effects.testimonials.Testimonial

@Composable
internal fun AnimatedTestimonialsPauseDemo() {
    val playback = rememberEffectPlayback()
    val testimonials = listOf(
        Testimonial(
            quote = "Setting up single sign-on took ten minutes, including the coffee.",
            name = "Priya Raman",
            role = "IT administrator at Hive Analytics",
        ),
        Testimonial(
            quote = "Support answered before I had finished writing the second paragraph.",
            name = "Marco Rossi",
            role = "Founder of Orbit Logistics",
        ),
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AnimatedTestimonials(testimonials = testimonials, modifier = Modifier.width(640.dp), playback = playback)
        Button(onClick = playback::toggle, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("Stop rotating".takeIf { playback.isPlaying } ?: "Rotate again")
        }
    }
}
