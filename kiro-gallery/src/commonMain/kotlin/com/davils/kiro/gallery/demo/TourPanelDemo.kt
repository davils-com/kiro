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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tour.Tour
import com.davils.kiro.ui.components.tour.TourStep
import com.davils.kiro.ui.components.tour.rememberTourState
import com.davils.kiro.ui.components.tour.tourTarget

@Composable
internal fun TourPanelDemo() {
    val tour = rememberTourState(
        TourStep(key = "deploy", title = "Deploy", description = "Ships the current branch to staging."),
        TourStep(key = "logs", title = "Logs", description = "Follows the output of the running release."),
    )
    Tour(
        state = tour,
        modifier = Modifier.size(width = 640.dp, height = 380.dp),
        panel = { step ->
            Text(step.title)
            Text(step.description, color = theme.colors.content.subtle)
            Row(modifier = Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = tour::close, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) { Text("Skip") }
                Button(onClick = tour::next, size = ButtonSize.Sm) { Text("Got it") }
            }
        },
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {}, modifier = Modifier.tourTarget(state = tour, key = "deploy")) { Text("Deploy") }
            Button(
                onClick = {},
                modifier = Modifier.tourTarget(state = tour, key = "logs"),
                variant = ButtonVariant.Outline,
            ) { Text("Logs") }
            Button(onClick = tour::start, variant = ButtonVariant.Secondary) { Text("Explain these buttons") }
        }
    }
}
