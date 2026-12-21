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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tour.Tour
import com.davils.kiro.ui.components.tour.TourStep
import com.davils.kiro.ui.components.tour.rememberTourState
import com.davils.kiro.ui.components.tour.tourTarget

@Composable
internal fun TourWelcomeDemo() {
    val tour = rememberTourState(
        TourStep(key = "welcome", title = "Welcome to Billing", description = "Three steps show you around."),
        TourStep(key = "usage", title = "Usage", description = "What this month costs so far.", side = Side.End),
        TourStep(key = "invoices", title = "Invoices", description = "Every invoice as a PDF.", side = Side.End),
    )
    Tour(state = tour, modifier = Modifier.size(width = 640.dp, height = 380.dp)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = tour::start, variant = ButtonVariant.Secondary) { Text("Show me around") }
            Text(
                text = "Usage: 412 of 1,000 build minutes",
                modifier = Modifier.tourTarget(state = tour, key = "usage"),
            )
            Text(
                text = "Invoices: 14 since January",
                modifier = Modifier.tourTarget(state = tour, key = "invoices"),
                color = theme.colors.content.subtle,
            )
        }
    }
}
