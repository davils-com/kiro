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

package com.davils.kiro.ui.media.videosurface.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.play.VideoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class FrameSpace(private val player: VideoPlayer, private val scale: ContentScale) {
    private var pause = Duration.ZERO
    var size: IntSize by mutableStateOf(IntSize.Zero)

    suspend fun follow() {
        val films = player.state.map { state -> state.info?.size }
        val spaces = combine(snapshotFlow { size }, films) { shown, film -> boundsOf(shown = shown, film = film) }
        spaces.distinctUntilChanged().collectLatest { bounds -> bounds?.let { space -> fit(space) } }
    }

    private suspend fun fit(bounds: VideoSize) {
        delay(pause)
        pause = SETTLED
        player.fit(bounds)
    }

    private fun boundsOf(shown: IntSize, film: VideoSize?): VideoSize? {
        val isEmpty = shown.width <= 0 || shown.height <= 0
        if (isEmpty || film == null) return null
        val own = Size(width = film.width.toFloat(), height = film.height.toFloat())
        val factor = scale.computeScaleFactor(srcSize = own, dstSize = shown.toSize())
        return VideoSize(width = side(own.width * factor.scaleX), height = side(own.height * factor.scaleY))
    }

    private fun side(length: Float): Int {
        val pixels = ceil(length).toInt()
        return pixels.coerceIn(minimumValue = 1, maximumValue = LARGEST)
    }

    private companion object {
        const val LARGEST: Int = 8_192
        val SETTLED: Duration = 200.milliseconds
    }
}
