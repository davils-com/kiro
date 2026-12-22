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
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferContentBuilder
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.linksIn
import com.davils.kiro.ui.transfer.content.receivedContent
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import java.awt.Image
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.image.BufferedImage
import java.io.File

private const val PROPERTY_LIST: String = "<?xml"

private const val LINK_START: String = "<string>"

private const val LINK_END: String = "</string>"

internal fun localContentOf(transferable: Transferable): TransferContent? {
    if (transferable is AwtTransferable) return transferable.content
    val local = dataOf(transferable = transferable, flavor = Flavors.local) as? LocalContent
    return local?.content
}

internal fun kindsOf(transferable: Transferable): Set<TransferKind> {
    localContentOf(transferable)?.let { content -> return content.kinds }
    return TransferKind.entries.filterTo(mutableSetOf()) { kind -> flavorOf(transferable, kind) != null }
}

internal fun readFrom(
    transferable: Transferable,
    kinds: Set<TransferKind>,
): Outcome<TransferContent?, TransferRefusal> {
    val local = localContentOf(transferable) ?: return foreignFrom(transferable = transferable, kinds = kinds)
    return Outcome.Success(local.takeIf { content -> content.kinds.any { kind -> kind in kinds } })
}

private fun foreignFrom(
    transferable: Transferable,
    kinds: Set<TransferKind>,
): Outcome<TransferContent?, TransferRefusal> {
    val offered = kindsOf(transferable).intersect(kinds)
    val parts = offered.associateWith { kind -> partOf(transferable = transferable, kind = kind) }
    val refusal = refusalOf(parts)
    if (refusal != null) return Outcome.Failure(refusal)
    return receivedContent { parts.forEach { [kind, part] -> take(kind = kind, part = part) } }
}

private fun refusalOf(parts: Map<TransferKind, Any?>): TransferRefusal? {
    val image = parts[TransferKind.Image] as? Image
    if (image != null && isHuge(image)) return TransferRefusal.TooLarge
    val isGone = parts.isNotEmpty() && parts.values.all { part -> part == null }
    return TransferRefusal.Unreadable.takeIf { isGone }
}

private fun TransferContentBuilder.take(kind: TransferKind, part: Any?) {
    when (kind) {
        TransferKind.Text -> (part as? String)?.let(::text)
        TransferKind.Html -> (part as? String)?.let(::html)
        TransferKind.Links -> linksOf(part as? String).forEach(::link)
        TransferKind.Image -> (part as? Image)?.let(::bitmapOf)?.let(::image)
        TransferKind.Files -> (part as? Collection<*>)?.let(::takeFiles)
        TransferKind.Values -> Unit
    }
}

private fun TransferContentBuilder.takeFiles(files: Collection<*>) {
    files.filterIsInstance<TransferFile>().forEach(::file)
}

private fun partOf(transferable: Transferable, kind: TransferKind): Any? {
    val flavor = flavorOf(transferable, kind)
    val data = flavor?.let { offered -> dataOf(transferable = transferable, flavor = offered) }
    if (kind != TransferKind.Files) return data
    return isolated { filesOf(data) }.getOrNull()
}

private fun flavorOf(transferable: Transferable, kind: TransferKind): DataFlavor? {
    val known = when (kind) {
        TransferKind.Text -> listOf(DataFlavor.stringFlavor)
        TransferKind.Html -> Flavors.html
        TransferKind.Links -> linkFlavorsOf(transferable)
        TransferKind.Image -> listOf(DataFlavor.imageFlavor)
        TransferKind.Files -> listOf(DataFlavor.javaFileListFlavor)
        TransferKind.Values -> emptyList()
    }
    return known.firstOrNull { flavor -> isOffered(transferable, flavor) }
}

private fun linkFlavorsOf(transferable: Transferable): List<DataFlavor> {
    val hasFiles = isOffered(transferable, DataFlavor.javaFileListFlavor)
    return listOf(Flavors.links).filterNot { hasFiles }
}

private fun isOffered(transferable: Transferable, flavor: DataFlavor): Boolean {
    val offered = isolated { transferable.isDataFlavorSupported(flavor) }
    return offered.getOrDefault(false)
}

private fun dataOf(transferable: Transferable, flavor: DataFlavor): Any? {
    if (!isOffered(transferable, flavor)) return null
    val data = isolated { transferable.getTransferData(flavor) }
    return data.getOrNull()
}

private fun filesOf(part: Any?): List<TransferFile> {
    val list = (part as? List<*>).orEmpty()
    val files = list.filterIsInstance<File>()
    return files.map { file -> transferFile(file.toPath()) }
}

private fun linksOf(list: String?): List<String> {
    val text = list.orEmpty()
    val lines = appleLinkOf(text)?.let { link -> sequenceOf(link) } ?: text.lineSequence()
    return linksIn(lines)
}

private fun appleLinkOf(text: String): String? {
    if (!text.startsWith(PROPERTY_LIST)) return null
    val link = text.substringAfter(LINK_START).substringBefore(LINK_END)
    return link.replace(oldValue = "&amp;", newValue = "&")
}

private fun isHuge(image: Image): Boolean {
    val pixels = image.getWidth(null).toLong() * image.getHeight(null).toLong()
    return pixels > Limits.MAX_IMAGE_PIXELS
}

private fun bitmapOf(image: Image): ImageBitmap? {
    val isSized = image.getWidth(null) > 0 && image.getHeight(null) > 0
    if (!isSized) return null
    val bitmap = image as? BufferedImage ?: drawn(image)
    return bitmap.toComposeImageBitmap()
}

private fun drawn(image: Image): BufferedImage {
    val drawn = BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB)
    val graphics = drawn.createGraphics()
    graphics.drawImage(image, 0, 0, null)
    graphics.dispose()
    return drawn
}
