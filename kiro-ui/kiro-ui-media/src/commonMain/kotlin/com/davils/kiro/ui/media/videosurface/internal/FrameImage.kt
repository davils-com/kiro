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

import com.davils.kiro.platform.video.VideoSize
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Data
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

internal class FrameImage(memory: Data, size: VideoSize, type: ColorType) {
    private val info = ImageInfo(
        width = size.width,
        height = size.height,
        colorType = type,
        alphaType = ColorAlphaType.OPAQUE,
    )
    private val image = Image.makeRaster(imageInfo = info, data = memory, rowBytes = info.minRowBytes)

    fun <T> read(block: (Image) -> T): T = block(image)

    fun close() {
        image.close()
    }
}
