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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.ai.artifact.ArtifactDownloadAction
import com.davils.kiro.ui.ai.artifact.ArtifactRegenerateAction
import com.davils.kiro.ui.ai.generatedimage.GeneratedImage
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay

@Composable
internal fun GeneratedImageDemo() {
    var isGenerating by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Prompt: hills at sunset, flat colors") }
    val colors = theme.colors
    val picture = remember(colors) { GeneratedPicture(colors) }
    LaunchedEffect(isGenerating) {
        if (isGenerating) {
            delay(timeMillis = 1_500)
            isGenerating = false
        }
    }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GeneratedImage(
            painter = picture.takeUnless { isGenerating },
            description = "Green hills below a low orange sun",
            actions = {
                ArtifactDownloadAction(onClick = { status = "Saved hills-at-sunset.png" })
                ArtifactRegenerateAction(onClick = { isGenerating = true })
            },
        )
        Text(status)
    }
}
