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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.effects.testimonials.AnimatedTestimonials
import com.davils.kiro.ui.effects.testimonials.Testimonial

@Composable
internal fun AnimatedTestimonialsDemo() {
    val testimonials = listOf(
        Testimonial(
            quote = "Our month-end close went from four days to one. The reports simply load.",
            name = "Helena Brandt",
            role = "CFO at Northwind Freight",
        ),
        Testimonial(
            quote = "We replaced three tools with one workspace and nobody asked for the old ones back.",
            name = "Daniel Okafor",
            role = "Head of operations at Cumulus Hosting",
        ),
        Testimonial(
            quote = "The audit log answered every question our regulator had in a single afternoon.",
            name = "Yuki Tanaka",
            role = "Compliance lead at Bastion Insurance",
        ),
    )
    AnimatedTestimonials(testimonials = testimonials, modifier = Modifier.width(640.dp))
}
