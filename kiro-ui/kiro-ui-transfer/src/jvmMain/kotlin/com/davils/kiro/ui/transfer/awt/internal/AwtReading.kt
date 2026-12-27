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
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.io.File

private const val PROPERTY_LIST: String = "<?xml"

private const val OS_NAME: String = "os.name"

private const val LINUX: String = "linux"

private const val FILE: String = "file:"

private const val LINK_START: String = "<string>"

private const val LINK_END: String = "</string>"

internal fun localContentOf(transferable: Transferable): TransferContent? {
    if (transferable is AwtTransferable) return transferable.content
    val local = dataOf(transferable = transferable, flavor = Flavors.local) as? LocalContent
    return local?.content
}

internal fun kindsOf(
    transferable: Transferable,
    osName: String = System.getProperty(OS_NAME).orEmpty(),
): Set<TransferKind> {
    val _ = EncodedImages.register()
    localContentOf(transferable)?.let { content -> return content.kinds }
    return TransferKind.entries.filterTo(mutableSetOf()) { kind ->
        val isHidden = kind == TransferKind.Links && !mayHaveLinks(transferable = transferable, osName = osName)
        !isHidden && flavorOf(transferable, kind) != null
    }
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
    val refusal = refusalOf(parts.values)
    if (refusal != null) return Outcome.Failure(refusal)
    return receivedContent { parts.forEach { [kind, part] -> take(kind = kind, part = part.getOrNull()) } }
}

private fun refusalOf(parts: Collection<Outcome<Any, TransferRefusal>>): TransferRefusal? {
    val refusals = parts.mapNotNull { part -> part.failureOrNull() }
    val isGone = parts.isNotEmpty() && refusals.size == parts.size
    return refusals.firstOrNull { refusal -> refusal == TransferRefusal.TooLarge }
        ?: TransferRefusal.Unreadable.takeIf { isGone }
}

private fun TransferContentBuilder.take(kind: TransferKind, part: Any?) {
    when (kind) {
        TransferKind.Text -> (part as? String)?.let(::text)
        TransferKind.Html -> (part as? String)?.let(::html)
        TransferKind.Links -> elementsOf<String>(part).forEach(::link)
        TransferKind.Image -> (part as? ImageBitmap)?.let(::image)
        TransferKind.Files -> elementsOf<TransferFile>(part).forEach(::file)
        TransferKind.Values -> Unit
    }
}

private inline fun <reified T> elementsOf(part: Any?): List<T> {
    val elements = (part as? List<*>).orEmpty()
    return elements.filterIsInstance<T>()
}

private fun partOf(transferable: Transferable, kind: TransferKind): Outcome<Any, TransferRefusal> {
    if (kind == TransferKind.Image) return imageOf(transferable)
    val flavor = flavorOf(transferable, kind)
    val data = flavor?.let { offered -> dataOf(transferable = transferable, flavor = offered) }
    val files = isolated { filesOf(data) }.getOrDefault(emptyList())
    val part = when (kind) {
        TransferKind.Text, TransferKind.Html -> data as? String
        TransferKind.Links -> linksOf(transferable).ifEmpty { null }
        TransferKind.Files -> files.ifEmpty { null }
        TransferKind.Image, TransferKind.Values -> null
    }
    return part?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(TransferRefusal.Unreadable)
}

private fun flavorOf(transferable: Transferable, kind: TransferKind): DataFlavor? {
    val known = when (kind) {
        TransferKind.Text -> listOf(DataFlavor.stringFlavor)
        TransferKind.Html -> Flavors.html
        TransferKind.Links -> listOf(Flavors.links)
        TransferKind.Image -> listOf(DataFlavor.imageFlavor)
        TransferKind.Files -> listOf(DataFlavor.javaFileListFlavor)
        TransferKind.Values -> emptyList()
    }
    return known.firstOrNull { flavor -> isOffered(transferable, flavor) }
}

private fun mayHaveLinks(transferable: Transferable, osName: String): Boolean {
    if (!isOffered(transferable, DataFlavor.javaFileListFlavor)) return true
    val isShown = dataOf(transferable = transferable, flavor = Flavors.links) != null
    val isLinux = osName.startsWith(prefix = LINUX, ignoreCase = true)
    return linksOf(transferable).isNotEmpty() || (!isShown && isLinux)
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
    val files = elementsOf<File>(part)
    return files.map { file -> transferFile(file.toPath()) }
}

private fun linksOf(transferable: Transferable): List<String> {
    val list = dataOf(transferable = transferable, flavor = Flavors.links) as? String
    val text = list.orEmpty()
    val lines = appleLinkOf(text)?.let { link -> sequenceOf(link) } ?: text.lineSequence()
    val hasFiles = isOffered(transferable, DataFlavor.javaFileListFlavor)
    return linksIn(lines.filterNot { line -> hasFiles && line.startsWith(prefix = FILE, ignoreCase = true) })
}

private fun appleLinkOf(text: String): String? {
    if (!text.startsWith(PROPERTY_LIST)) return null
    val link = text.substringAfter(LINK_START).substringBefore(LINK_END)
    return link.replace(oldValue = "&amp;", newValue = "&")
}
