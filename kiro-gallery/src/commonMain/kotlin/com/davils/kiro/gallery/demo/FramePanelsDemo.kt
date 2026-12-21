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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.frame.Frame
import com.davils.kiro.ui.media.frame.FrameHeader
import com.davils.kiro.ui.media.frame.FramePanel

@Composable
internal fun FramePanelsDemo() {
    Frame(modifier = Modifier.width(420.dp)) {
        FrameHeader(
            title = "Camera 3",
            description = "Loading dock",
            action = {
                Button(onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Sm) { Text(text = "Open") }
            },
        )
        FramePanel(isPadded = false) {
            Image(
                painter = rememberSampleLandscape(),
                contentDescription = "The loading dock in daylight",
                modifier = Modifier.fillMaxWidth().aspectRatio(ratio = 2f),
                contentScale = ContentScale.Crop,
            )
        }
        FramePanel(isPadded = false) {
            Image(
                painter = rememberSampleLandscape(isGraded = false),
                contentDescription = "The loading dock through the night sensor",
                modifier = Modifier.fillMaxWidth().aspectRatio(ratio = 2f),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
