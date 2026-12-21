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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.media.imagecropper.ImageCropper

@Composable
internal fun ImageCropperAvatarDemo() {
    val landscape = rememberSampleLandscape()
    var area by remember { mutableStateOf(Rect(left = 0.3f, top = 0.1f, right = 0.6f, bottom = 0.6f)) }
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        ImageCropper(
            painter = landscape,
            value = area,
            onValueChange = { area = it },
            modifier = Modifier.size(width = 320.dp, height = 220.dp),
            aspectRatio = 1f,
        )
        Image(
            painter = Cropped(source = landscape, area = area),
            contentDescription = "Preview of the cropped picture",
            modifier = Modifier.size(96.dp).clip(CircleShape),
        )
    }
}
