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

import androidx.compose.ui.graphics.toAwtImage
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.path
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.awt.datatransfer.UnsupportedFlavorException
import java.nio.file.Path

private const val COPIED: String = "copy"

internal class AwtTransferable private constructor(
    val content: TransferContent?,
    offers: List<Offer>,
) : Transferable {
    private val offered: Map<DataFlavor, () -> Any> = offers.toMap()

    override fun getTransferDataFlavors(): Array<DataFlavor> = offered.keys.toTypedArray()

    override fun isDataFlavorSupported(flavor: DataFlavor): Boolean = flavor in offered

    override fun getTransferData(flavor: DataFlavor): Any {
        val offer = offered[flavor] ?: throw UnsupportedFlavorException(flavor)
        return offer()
    }

    override fun toString(): String = "AwtTransferable(${content ?: "empty"})"

    companion object {
        val Empty: AwtTransferable = AwtTransferable(content = null, offers = emptyList())

        fun copied(content: TransferContent, isConcealed: Boolean, mark: String): AwtTransferable {
            val marks = ConcealedFlavors.marks.filter { isConcealed }
            val offers = buildList {
                addAll(offersOf(content))
                addAll(copiedFilesOf(content))
                addAll(marks.map { [flavor, value] -> flavor to { value.inputStream() } })
                add(OwnerMark.flavor to { mark.byteInputStream() })
            }
            return AwtTransferable(content = content, offers = offers)
        }

        fun dragged(content: TransferContent): AwtTransferable {
            val local = Flavors.local to { LocalContent(content) }
            return AwtTransferable(content = content, offers = listOf(local) + offersOf(content))
        }
    }
}

private fun offersOf(content: TransferContent): List<Offer> = buildList {
    content.text?.let { text -> this += DataFlavor.stringFlavor to { text } }
    content.html?.let { html -> this += Flavors.html.map { flavor -> flavor to { html } } }
    content.image?.let { image -> this += DataFlavor.imageFlavor to { image.toAwtImage() } }
    addAll(LinkOffers.of(content.links))
    val files = pathsOf(content).map(Path::toFile)
    if (files.isNotEmpty()) this += DataFlavor.javaFileListFlavor to { files }
}

private fun pathsOf(content: TransferContent): List<Path> = content.files.mapNotNull(TransferFile::path)

private fun copiedFilesOf(content: TransferContent): List<Offer> {
    val uris = pathsOf(content).map { path -> "${path.toUri()}" }
    if (uris.isEmpty()) return emptyList()
    NativeFormats.register(flavor = Flavors.copiedFiles, native = Flavors.COPIED_FILES)
    val text = "$COPIED\n${uris.joinToString(separator = "\n")}"
    return listOf(Flavors.copiedFiles to { text.byteInputStream() })
}
