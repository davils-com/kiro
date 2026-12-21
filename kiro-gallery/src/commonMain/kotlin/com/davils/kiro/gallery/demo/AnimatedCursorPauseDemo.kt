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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.effects.animatedcursor.AnimatedCursor
import com.davils.kiro.ui.effects.animatedcursor.CursorStop
import com.davils.kiro.ui.effects.rememberEffectPlayback

@Composable
internal fun AnimatedCursorPauseDemo() {
    val playback = rememberEffectPlayback()
    val tour = listOf(
        CursorStop(x = 0.15f, y = 0.2f),
        CursorStop(x = 0.8f, y = 0.35f, isClick = true, label = "Mara"),
        CursorStop(x = 0.4f, y = 0.8f, label = "Mara"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(width = 360.dp, height = 200.dp)
                .surface(shape = theme.radii.shape(theme.radii.lg), color = theme.colors.surface.sunken),
        ) {
            AnimatedCursor(stops = tour, modifier = Modifier.matchParentSize(), playback = playback)
        }
        Button(onClick = playback::toggle, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("Pause the tour".takeIf { playback.isPlaying } ?: "Play the tour")
        }
    }
}
