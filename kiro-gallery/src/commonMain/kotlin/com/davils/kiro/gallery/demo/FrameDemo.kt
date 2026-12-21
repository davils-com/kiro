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
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.frame.Frame
import com.davils.kiro.ui.media.frame.FrameFooter
import com.davils.kiro.ui.media.frame.FrameHeader
import com.davils.kiro.ui.media.frame.FramePanel

@Composable
internal fun FrameDemo() {
    Frame(modifier = Modifier.width(420.dp)) {
        FrameHeader(title = "Site survey", description = "Rooftop antenna, north side")
        FramePanel(isPadded = false) {
            Image(
                painter = rememberSampleLandscape(),
                contentDescription = "Hills below the antenna site at noon",
                modifier = Modifier.fillMaxWidth().aspectRatio(ratio = 1.6f),
                contentScale = ContentScale.Crop,
            )
        }
        FrameFooter { Text(text = "Taken on 14 March, 12:05") }
    }
}
