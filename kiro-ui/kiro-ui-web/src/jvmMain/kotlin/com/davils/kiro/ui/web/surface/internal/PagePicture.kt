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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewPixels
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Pixmap

internal class PagePicture(private val view: PaintedView) {
    private var image: ImageBitmap? by mutableStateOf(null)

    fun refresh() {
        var isPainted = false
        view.read { pixels ->
            replace(copyOf(pixels))
            isPainted = true
        }
        if (!isPainted) replace(null)
    }

    fun draw(scope: DrawScope) {
        image?.let(scope::drawImage)
    }

    fun close() {
        replace(null)
    }

    private fun replace(next: ImageBitmap?) {
        val last = image
        image = next
        last?.run { asSkiaBitmap().use(Bitmap::reset) }
    }

    private fun copyOf(pixels: ViewPixels): ImageBitmap {
        val info = ImageInfo(
            width = pixels.width,
            height = pixels.height,
            colorType = ColorType.BGRA_8888,
            alphaType = ColorAlphaType.OPAQUE,
        )
        return Pixmap.make(info = info, addr = pixels.address, rowBytes = pixels.stride).use { memory ->
            Image.makeFromPixmap(memory).use(Image::toComposeImageBitmap)
        }
    }
}
