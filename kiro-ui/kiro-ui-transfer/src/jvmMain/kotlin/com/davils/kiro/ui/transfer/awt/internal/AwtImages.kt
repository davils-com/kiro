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

package com.davils.kiro.ui.transfer.awt.internal

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import java.awt.Image
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.image.BufferedImage
import java.awt.image.MultiResolutionImage
import java.io.InputStream
import javax.imageio.ImageIO
import javax.imageio.ImageReader
import javax.imageio.stream.MemoryCacheImageInputStream

private val TooLarge: ReceivedImage = Outcome.Failure(TransferRefusal.TooLarge)

internal fun imageOf(transferable: Transferable): ReceivedImage {
    val files = EncodedImages.offeredBy(transferable).asSequence()
    val read = files.firstNotNullOfOrNull { flavor -> readImage(transferable = transferable, flavor = flavor) }
    return read ?: drawnImage(transferable)
}

private fun readImage(transferable: Transferable, flavor: DataFlavor): ReceivedImage? {
    val read = isolated {
        val stream = transferable.getTransferData(flavor) as? InputStream
        stream?.use { file -> MemoryCacheImageInputStream(file).use(::readImage) }
    }
    return read.getOrNull()
}

private fun readImage(file: MemoryCacheImageInputStream): ReceivedImage? {
    val readers = ImageIO.getImageReaders(file).asSequence()
    val reader = readers.firstOrNull() ?: return null
    try {
        reader.setInput(file, true, true)
        return readImage(reader)
    } finally {
        reader.dispose()
    }
}

private fun readImage(reader: ImageReader): ReceivedImage {
    if (isHuge(width = reader.getWidth(0), height = reader.getHeight(0))) return TooLarge
    return Outcome.Success(bitmapOf(reader.read(0)))
}

private fun drawnImage(transferable: Transferable): ReceivedImage {
    val drawn = isolated {
        val image = transferable.getTransferData(DataFlavor.imageFlavor) as? Image
        image?.let(::drawnImage)
    }
    return drawn.getOrNull() ?: Outcome.Failure(TransferRefusal.Unreadable)
}

private fun drawnImage(image: Image): ReceivedImage? {
    if (isHuge(image)) return TooLarge
    val largest = largestOf(image)
    val isSized = largest.getWidth(null) > 0 && largest.getHeight(null) > 0
    val bitmap = largest.takeIf { isSized && !isHuge(largest) }?.let(::bitmapOf)
    return bitmap?.let { found -> Outcome.Success(found) } ?: TooLarge.takeIf { isSized }
}

private fun largestOf(image: Image): Image {
    val sizes = (image as? MultiResolutionImage)?.resolutionVariants.orEmpty()
    return sizes.maxByOrNull { size -> size.getWidth(null).toLong() * size.getHeight(null) } ?: image
}

private fun isHuge(image: Image): Boolean = isHuge(width = image.getWidth(null), height = image.getHeight(null))

private fun isHuge(width: Int, height: Int): Boolean = width.toLong() * height > Limits.MAX_IMAGE_PIXELS

private fun bitmapOf(image: Image): ImageBitmap {
    val plain = (image as? BufferedImage)?.takeIf { found -> found.type == BufferedImage.TYPE_INT_ARGB }
    return (plain ?: drawn(image)).toComposeImageBitmap()
}

private fun drawn(image: Image): BufferedImage {
    val drawn = BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB)
    val graphics = drawn.createGraphics()
    graphics.drawImage(image, 0, 0, null)
    graphics.dispose()
    return drawn
}
