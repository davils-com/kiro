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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.overlay.Align
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tour.Tour
import com.davils.kiro.ui.components.tour.TourStep
import com.davils.kiro.ui.components.tour.rememberTourState
import com.davils.kiro.ui.components.tour.tourTarget

@Composable
internal fun TourDemo() {
    val tour = rememberTourState(
        TourStep(key = "search", title = "Search everything", description = "Find projects, people and files."),
        TourStep(
            key = "create",
            title = "Start a project",
            description = "A project begins with a name and a team.",
            align = Align.Start,
        ),
        TourStep(
            key = "invite",
            title = "Invite your team",
            description = "People you invite can comment right away.",
            side = Side.Top,
            align = Align.End,
        ),
    )
    Tour(state = tour, modifier = Modifier.size(width = 640.dp, height = 380.dp)) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {},
                    modifier = Modifier.tourTarget(state = tour, key = "search"),
                    variant = ButtonVariant.Outline,
                ) { Text("Search") }
                Button(onClick = {}, modifier = Modifier.tourTarget(state = tour, key = "create")) {
                    Text("New project")
                }
            }
            Button(
                onClick = tour::start,
                modifier = Modifier.align(Alignment.Center),
                variant = ButtonVariant.Secondary,
            ) { Text("Start the tour") }
            Button(
                onClick = {},
                modifier = Modifier.align(Alignment.BottomEnd).tourTarget(state = tour, key = "invite"),
                variant = ButtonVariant.Outline,
            ) { Text("Invite") }
        }
    }
}
