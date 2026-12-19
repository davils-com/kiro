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

@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalWasmJsInterop::class)

package com.davils.kiro.ui.transfer.drag.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.domDataTransferOrNull
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferContentBuilder
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.internal.BrowserTransferFile
import com.davils.kiro.ui.transfer.content.linksIn
import com.davils.kiro.ui.transfer.content.receivedContent
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kore.core.outcome.Outcome

private val MimeTypes: Map<TransferKind, String> = mapOf(
    TransferKind.Text to "text/plain",
    TransferKind.Html to "text/html",
    TransferKind.Links to "text/uri-list",
    TransferKind.Files to "Files",
)

internal actual fun transferDataOf(session: DragSession, grip: Offset): DragAndDropTransferData {
    BrowserDrag.begin(session)
    return DragAndDropTransferData()
}

internal actual fun offerOf(event: DragAndDropEvent): Offer {
    val local = BrowserDrag.session?.content ?: return foreignOfferOf(event)
    return offerOf(local)
}

private fun foreignOfferOf(event: DragAndDropEvent): Offer {
    BrowserDrag.watch()
    val data = event.transferData?.domDataTransferOrNull
    val kinds = MimeTypes.filterValues { type -> data != null && hasType(data, type) }
    return Offer(kinds.keys)
}

internal actual fun actionOf(event: DragAndDropEvent, allowed: List<TransferAction>): TransferAction? {
    val offered = BrowserDrag.session?.actions ?: listOf(TransferAction.Copy)
    return offered.firstOrNull { action -> action in allowed }
}

internal actual fun contentOf(
    event: DragAndDropEvent,
    kinds: Set<TransferKind>,
): Outcome<TransferContent?, TransferRefusal> {
    val local = BrowserDrag.session?.content ?: return droppedContentOf(kinds)
    return Outcome.Success(local.takeIf { content -> content.kinds.any { kind -> kind in kinds } })
}

private fun droppedContentOf(kinds: Set<TransferKind>): Outcome<TransferContent?, TransferRefusal> {
    val data = BrowserDrag.takeDropped() ?: return Outcome.Failure(TransferRefusal.Unreadable)
    return receivedContent { kinds.forEach { kind -> take(kind = kind, data = data) } }
}

internal actual fun settle(action: TransferAction?) {
    BrowserDrag.settle(action)
}

internal actual fun watchEnd(onEnd: () -> Unit) {
    BrowserDrag.watchEnd(onEnd)
}

private fun TransferContentBuilder.take(kind: TransferKind, data: JsAny) {
    when (kind) {
        TransferKind.Text -> textOf(data, kind)?.let(::text)
        TransferKind.Html -> textOf(data, kind)?.let(::html)
        TransferKind.Links -> linksOf(data).forEach(::link)
        TransferKind.Files -> filesOf(data).forEach(::file)
        TransferKind.Image, TransferKind.Values -> Unit
    }
}

private fun textOf(data: JsAny, kind: TransferKind): String? = dataOf(data, MimeTypes.getValue(kind)).ifEmpty { null }

private fun linksOf(data: JsAny): List<String> {
    val text = textOf(data, TransferKind.Links).orEmpty()
    return linksIn(text.lineSequence())
}

private fun filesOf(data: JsAny): List<BrowserTransferFile> {
    val count = minOf(countOf(data), Limits.MAX_FILES + 1)
    return List(count) { index -> BrowserTransferFile(fileAt(data, index)) }
}

@JsFun("(data, type) => Array.from(data.types).includes(type)")
private external fun hasType(data: JsAny, type: String): Boolean

@JsFun("(data, type) => data.getData(type)")
private external fun dataOf(data: JsAny, type: String): String

@JsFun("(data) => data.files.length")
private external fun countOf(data: JsAny): Int

@JsFun("(data, index) => data.files[index]")
private external fun fileAt(data: JsAny, index: Int): JsAny
