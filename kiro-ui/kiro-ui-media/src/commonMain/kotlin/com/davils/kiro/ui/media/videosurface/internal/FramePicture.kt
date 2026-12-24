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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.layout.ContentScale
import com.davils.kiro.platform.video.frame.VideoFrame
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Image
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode

internal class FramePicture {
    private var image: FrameImage? by mutableStateOf(null)

    suspend fun show(frame: VideoFrame?) {
        val next = frame?.let { shown -> imageOf(shown) ?: return }
        replace(next)
    }

    fun draw(scope: DrawScope, scale: ContentScale) {
        image?.read { shown -> draw(scope = scope, scale = scale, shown = shown) }
    }

    private fun draw(scope: DrawScope, scale: ContentScale, shown: Image) {
        val own = Size(width = shown.width.toFloat(), height = shown.height.toFloat())
        val factor = scale.computeScaleFactor(srcSize = own, dstSize = scope.size)
        val width = own.width * factor.scaleX
        val height = own.height * factor.scaleY
        val place = Rect.makeXYWH(
            l = (scope.size.width - width) / 2,
            t = (scope.size.height - height) / 2,
            w = width,
            h = height,
        )
        val whole = Rect.makeWH(w = own.width, h = own.height)
        paint(scope.drawContext.canvas.skiaCanvas, shown, whole, place, SamplingMode.LINEAR, null, true)
    }

    fun close() {
        replace(null)
    }

    private fun replace(next: FrameImage?) {
        val last = image
        image = next
        last?.close()
    }

    private companion object {
        val paint: (Canvas, Image, Rect, Rect, SamplingMode, Paint?, Boolean) -> Unit = Canvas::drawImageRect
    }
}
