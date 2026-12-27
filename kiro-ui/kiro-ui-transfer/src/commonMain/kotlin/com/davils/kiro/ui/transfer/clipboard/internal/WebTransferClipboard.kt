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

package com.davils.kiro.ui.transfer.clipboard.internal

import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.receivedContent
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.flatMap
import com.davils.kore.core.outcome.map
import com.davils.kore.core.outcome.mapFailure

private val MimeTypes: Map<TransferKind, String> = mapOf(
    TransferKind.Text to "text/plain",
    TransferKind.Html to "text/html",
    TransferKind.Image to "image/png",
)

internal class WebTransferClipboard(private val port: WebClipboardPort) : TransferClipboard {
    override suspend fun kinds(): Outcome<Set<TransferKind>, ClipboardFailure> = port.types().map(::kindsOf)

    override suspend fun read(kinds: Set<TransferKind>): Outcome<TransferContent?, ClipboardFailure> {
        val types = MimeTypes.filterKeys { kind -> kind in kinds }
        if (types.isEmpty()) return Outcome.Success(null)
        val read = port.read(types.values.toSet())
        return read.flatMap(::contentOf)
    }

    override suspend fun write(
        content: TransferContent,
        isSensitive: Boolean,
    ): Outcome<ClipboardReceipt, ClipboardFailure> {
        val parts = partsOf(content)
        if (parts.isEmpty()) return Outcome.Failure(ClipboardFailure.Unsupported)
        val types = parts.mapKeys { [kind, _] -> MimeTypes.getValue(kind) }
        val isLinked = content.text == null && TransferKind.Text in parts
        val taken = parts.keys + setOf(TransferKind.Links).filter { isLinked }
        port.forget()
        return port.write(types).map { ClipboardReceipt(omitted = content.kinds - taken, isConcealed = false) }
    }

    override suspend fun release(content: TransferContent): Outcome<Boolean, ClipboardFailure> {
        val cleared = clear()
        if (cleared.failureOrNull() == ClipboardFailure.Denied) port.emptyLater()
        return cleared.map { true }
    }

    override suspend fun clear(): Outcome<Unit, ClipboardFailure> {
        port.forget()
        return port.write(mapOf(MimeTypes.getValue(TransferKind.Text) to ""))
    }

    override fun toString(): String = "WebTransferClipboard"

    private fun kindsOf(types: Set<String>): Set<TransferKind> {
        val known = MimeTypes.filterValues { type -> type in types }
        return known.keys
    }

    private fun partsOf(content: TransferContent): Map<TransferKind, String> = buildMap {
        val text = content.text ?: content.links.joinToString(separator = "\n").ifEmpty { null }
        text?.let { found -> put(TransferKind.Text, found) }
        content.html?.let { html -> put(TransferKind.Html, html) }
        val image = content.image?.let(port::encode)
        image?.let { png -> put(TransferKind.Image, png) }
    }

    private fun contentOf(parts: Map<String, String>): Outcome<TransferContent?, ClipboardFailure> {
        val found = MimeTypes.mapValues { [_, type] -> parts[type].orEmpty() }
        val png = found.getValue(TransferKind.Image)
        val image = png.ifEmpty { null }?.let(port::decode)
        if (png.isNotEmpty() && image == null) return Outcome.Failure(ClipboardFailure.TooLarge)
        val text = found[TransferKind.Text]?.ifEmpty { null }
        val html = found[TransferKind.Html]?.ifEmpty { null }
        val received = receivedContent {
            text?.let(::text)
            html?.let(::html)
            image?.let(::image)
        }
        return received.mapFailure { ClipboardFailure.TooLarge }
    }
}
