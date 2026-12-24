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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.ui.components.skeleton.Skeleton
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.media.videosurface.toImageBitmap
import com.davils.kore.core.outcome.getOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val places = listOf(1.seconds, 7.seconds, 13.seconds, 19.seconds)
private val bounds = VideoSize(width = 320, height = 180)

private suspend fun stillOf(film: MediaSource, place: Duration): ImageBitmap? {
    val decoders = VideoDecoders()
    val frame = decoders.still(source = film, position = place, bounds = bounds).getOrNull() ?: return null
    return frame.toImageBitmap().also { frame.release() }
}

@Composable
internal fun VideoStillsDemo() {
    val film by rememberSampleFilm()
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        places.forEach { place ->
            val still by produceState<ImageBitmap?>(initialValue = null, film) {
                value = film?.let { source -> stillOf(film = source, place = place) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val size = Modifier.width(160.dp).height(90.dp).clip(theme.radii.shape(theme.radii.md))
                still?.let { picture -> Image(bitmap = picture, contentDescription = "The harbor", modifier = size) }
                    ?: Skeleton(modifier = size)
                Text("0:${place.inWholeSeconds.toString().padStart(length = 2, padChar = '0')}")
            }
        }
    }
}
