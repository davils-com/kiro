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

@file:OptIn(ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.transfer.drag.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.DragAndDropTransferable
import androidx.compose.ui.draganddrop.awtTransferable
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.awt.internal.AwtTransferable
import com.davils.kiro.ui.transfer.awt.internal.kindsOf
import com.davils.kiro.ui.transfer.awt.internal.localContentOf
import com.davils.kiro.ui.transfer.awt.internal.readFrom
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kore.core.outcome.Outcome
import java.awt.datatransfer.Transferable

private val ComposeActions: Map<TransferAction, DragAndDropTransferAction> = mapOf(
    TransferAction.Copy to DragAndDropTransferAction.Copy,
    TransferAction.Move to DragAndDropTransferAction.Move,
    TransferAction.Link to DragAndDropTransferAction.Link,
)

private val DragAndDropEvent.transferable: Transferable
    get() = nativeEvent as? Transferable ?: awtTransferable

internal actual fun transferDataOf(session: DragSession, grip: Offset): DragAndDropTransferData =
    DragAndDropTransferData(
        transferable = DragAndDropTransferable(AwtTransferable.dragged(session.content)),
        supportedActions = session.actions.map(ComposeActions::getValue),
        dragDecorationOffset = grip,
        onTransferCompleted = { action -> session.onFinish(actionOf(action)) },
    )

internal actual fun offerOf(event: DragAndDropEvent): Offer {
    val transferable = event.transferable
    return localContentOf(transferable)?.let(::offerOf) ?: Offer(kindsOf(transferable))
}

internal actual fun actionOf(event: DragAndDropEvent, allowed: List<TransferAction>): TransferAction? =
    actionOf(event.action)?.takeIf { action -> action in allowed }

internal actual fun contentOf(
    event: DragAndDropEvent,
    kinds: Set<TransferKind>,
): Outcome<TransferContent?, TransferRefusal> = readFrom(transferable = event.transferable, kinds = kinds)

internal actual fun settle(action: TransferAction?): Unit = Unit

internal actual fun watchEnd(onEnd: () -> Unit): Unit = Unit

private fun actionOf(action: DragAndDropTransferAction?): TransferAction? {
    val known = ComposeActions.entries.firstOrNull { [_, compose] -> compose == action }
    return known?.key
}
